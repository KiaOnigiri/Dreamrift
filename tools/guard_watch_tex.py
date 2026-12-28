"""The guards of one's own that stand and watch: the stone owl, the flame in the helmet of the hollow guard, the watchman's candle. Skins are painted on the models themselves
(form.py reads them out of guard/watch/client), so that feathers and light run on from one box into the next.
    python3 tools/guard_watch_tex.py [name ...]"""
import math, sys
from PIL import Image
from form import Form, Stuff, moved, noise3
from px import save
from tone import tones, blend, draw, Part, rod

J = 'guard/watch/client/'
MADE = {}
def made(f):
    MADE[f.__name__] = f
    return f

# ------------------------------------------------------------------------------------------------ the owl
DREAMSTONE = ('231c42', '3a3064', '564a86', '7468a6', '9185c2', 'aca1d6', 'c8bee9', 'e6dffa')
STONE = Stuff(DREAMSTONE, n=24, round=0.50, contrast=1.10, grain=(2.4, 0.045), rise=0.20, shade=0.36, lift=-0.05, rim=0.08)
PALE = STONE.but(ramp=('3a3266', '5a4f8c', '7f74ae', 'a298cc', 'bfb5e2', 'd8d0f2', 'eee9fc', 'fffdff'), n=24, lift=0.02)
DARK = STONE.but(ramp=('140f2a', '221a42', '352b5e', '4c407c', '67599a', '867ab6', 'aba0d4'), n=22, round=0.6, contrast=1.3)
GLASS = tones('4b5a9c', '7f93d0', 'aebff0', 'cfdcfc', 'e9f0ff', 'ffffff', n=12)
BRASS = [(*c, 255) for c in ((0x6b, 0x45, 0x12), (0xa8, 0x75, 0x2a), (0xdc, 0xae, 0x4c), (0xf7, 0xe3, 0x9a))]
RING = ('.332.',                                                              # the lens before one eye: a ring of brass, and in it one gleam
        '3g..2',
        '3...1',
        '2...1',
        '.111.')
HOLE = [(3, 2, 8, 255), (6, 4, 14, 255), (10, 7, 22, 255)]                     # what the eyes are: nothing at all, and a little of the night at its edge
CLEAR = (0, 0, 0, 0)

def coverts(k, row, by):
    """Feathers laid like tiles, two texels each way: a row that takes the light, and under it one with the gaps between their round ends, each second row half a feather aside."""
    if row % 2 == 0:
        return by * 0.55
    return -by if (k + row // 2) % 2 == 0 else by * 0.2

def drops(k, row, by):
    """The breast of an owl: short dark strokes, far from one another, each with a light edge under it."""
    a = (k + 2 * ((row // 2) % 2)) % 4
    if row % 2 == 0:
        return -by if a == 0 else by * 0.3 if a == 2 else 0.0
    return by * 0.45 if a == 0 else 0.0

MOON = ('.##.',                                                               # the crescent on its breast
        '##..',
        '##.#',
        '.##.')

@made
def stone_owl():
    f = Form.read(J + 'StoneOwlModel.java')
    f.lay('.*', STONE)
    f.lay(['plinth'], STONE.but(round=0.15, contrast=1.0, grain=(3.0, 0.05), lift=-0.12, rim=0.16))
    f.lay(['left_foot', 'right_foot'], DARK.but(lift=0.10))
    f.lay(['left_disc', 'right_disc'], PALE.but(round=0.25, contrast=0.8, shade=0.20))
    f.lay(['left_brow', 'right_brow'], PALE.but(round=0.4, lift=-0.02))
    f.lay(['left_wing', 'right_wing'], STONE.but(round=0.3, lift=0.05, shade=0.16, rim=0.10))
    f.lay(['beak'], DARK.but(lift=0.04, rim=0.16))
    f.lay(['left_lid', 'right_lid'], STONE.but(round=0.0, lift=0.04, shade=0.10, grain=(1.5, 0.02)))
    f.lay(['lens'], STONE.but(solid=False))                                      # (it is not always there, and throws no shade)
    f.paint()
    glow = Image.new('RGBA', (64, 64), CLEAR)
    def shine(t, k):
        """Moon glass: dull where it lies on the stone, and the same glass alight on the sheet of what shines."""
        glow.putpixel((t.u, t.v), GLASS[min(11, k + 2)])
        return GLASS[k]

    def finish(t):
        b = t.part.split('.')[0]
        side = t.face not in ('top', 'bottom')
        if b == 'lens':
            if t.face in ('front', 'back'):
                c = RING[t.fy][t.fx]
                return CLEAR if c == '.' or c == 'g' and t.face == 'back' else (0xe9, 0xf0, 0xff, 255) if c == 'g' else BRASS[int(c)]
            return CLEAR if (t.fy if side else t.fx) in (0, 4) else BRASS[{'top': 3, 'bottom': 0}.get(t.face, 2 if t.face == 'left' else 1)]
        if b in ('left_disc', 'right_disc') and t.face == 'front':
            x, y = abs(t.lx) - 2.5, t.ly + 2.5                                        # from the middle of the eye, outward and down
            if max(abs(x), abs(y)) < 1.6:
                return HOLE[0] if abs(x) + abs(y) < 1.6 else HOLE[1]
            if min(abs(x), abs(y)) > 1.6:
                return None
            if y > 1.6:                                                               # the glass is thickest under the eye, as a moon two days old is
                return shine(t, 7 if abs(x) < 0.6 else 6)
            if x > 1.6:
                return shine(t, 6 if y > 0.4 else 5 if y > -0.6 else 3)
            return 0.05 if y < -1.6 else shine(t, 4) if y > 0.4 else None
        if t.part == 'body.1' and t.face == 'front':
            x, y = int(math.floor(t.lx + 2)), int(math.floor(t.ly - 14))
            if 0 <= x < 4 and 0 <= y < 4 and MOON[y][x] == '#':
                return shine(t, 7 if x + y < 2 or (x, y) == (0, 2) else 5)
        if b == 'body' and side:
            row = int(math.floor(t.y - 12))
            if t.face == 'front':
                return drops(int(math.floor(t.x + 20)), row, 0.10)
            return coverts(int(math.floor((t.x if t.face == 'back' else t.z) + 20)), row, 0.07)
        if b in ('left_wing', 'right_wing') and side:
            if t.face in ('front', 'back'):
                return None
            k, row = int(math.floor(t.lz + 20.5)), int(math.floor(t.ly + 0.5))
            if t.part.endswith('.1') or row > 3:                                      # the long feathers, two texels each, with their ends paler
                last = t.part.endswith('.1') and t.fy == t.fh - 1
                return (-0.10 if k % 2 else 0.04) + (0.06 if last else 0.0)
            return coverts(k, row, 0.08)
        if b == 'tail' and t.face in ('back', 'front'):
            bar = t.fy % 3 == 2
            return (-0.11 if bar else 0.03) + (-0.06 if t.fx in (1, 3) else 0.03)
        if b == 'head':
            if t.face in ('left', 'right', 'back'):
                return coverts(int(math.floor((t.x if t.face == 'back' else t.z) + 20)), int(math.floor(t.ly + 10)), 0.06)
            if t.face == 'top':                                                       # a dark parting from the brows to the back of the head
                return -0.07 if abs(t.lx) < 1 else 0.03 if abs(t.lx) < 2 else drops(int(math.floor(t.lx + 20)), int(math.floor(t.lz + 20)), 0.06)
            return None
        if b in ('left_foot', 'right_foot') and t.face in ('front', 'top'):
            return -0.20 if t.fx == 1 and (t.face == 'front' or t.fy > 1) else 0.05
        if b in ('left_ear', 'right_ear') and t.face == 'front':
            return -0.12 if t.part[-1] != '1' and t.fx == (1 if b == 'right_ear' else 1) and t.fy < 3 else None
        if b[:-1] in ('left_lid', 'right_lid') and t.face == 'front':
            return -0.22 if t.fy == t.fh - 1 else 0.07 if t.fy == 0 else 0.02          # below a lid is the line of its lashes
        return None
    f.over(finish)
    f.save('entity/stone_owl.png')
    save(glow, 'entity/stone_owl_eyes.png')

# ------------------------------------------------------------------------------------------------ the candle, and its flame
HONEY = tones('54280c', '844712', 'b87224', 'dc9f3e', 'f2c86a', 'fce6a4', 'fffae0')
THREAD = tones('2c1c58', '4d3494', '7552c0', '9f7ae4', 'c9a2f4', 'f0c8ee', 'fff4e6')
SOOT = tones('0c0a14', '1c1824', '342c3c', '54465a', '7c6a80')

@made
def hollow_candle():
    """The stub in the helmet, wound with a thread; the side of it is the same from its upper edge down, however much of it is left."""
    img = Image.new('RGBA', (16, 16), CLEAR)
    top = ('686', '835', '654')                                                       # the pool of melted wax about the wick
    for y in range(3):
        for x in range(3):
            img.putpixel((3 + x, y), HONEY[int(top[y][x])])
            img.putpixel((6 + x, y), HONEY[1])
    for x in range(12):
        side, k = x // 3, x % 3
        for y in range(4):
            t = (5.6, 6.6, 4.6, 3.6)[side] - (k == 2) * 1.0 - y * 0.35 + (0.9 if y == 0 else 0.0)
            c = HONEY[max(1, min(8, int(round(t))))]
            if (x + 2 * y) % 6 < 2 and y > 0:                                         # the thread runs round and down
                c = THREAD[max(2, min(8, int(round(t + 0.4))))]
            img.putpixel((x, 3 + y), c)
    for x, y in ((4, 3), (4, 4), (10, 3)):                                            # it has run over
        img.putpixel((x, y), HONEY[8 if y == 3 else 7])
    for x in range(12, 16):
        img.putpixel((x, 1), SOOT[2])
    img.putpixel((13, 0), (255, 170, 80, 255)); img.putpixel((14, 0), SOOT[1])
    save(img, 'entity/hollow_candle.png')

@made
def hollow_flame():
    """Four times a flame, warm; and under them the same burning blue."""
    warm = {'core': ('fffbe2', 'fff0a8'), 'mid': ('ffd45c', 'ffbe42'), 'edge': ('f98f2a', 'e86a22'), 'foot': ('b478f0', '7a52d6')}
    cold = {'core': ('ffffff', 'e4f4ff'), 'mid': ('aedcff', '8cc2ff'), 'edge': ('628ef4', '4a6ade'), 'foot': ('8a62e8', '5a3cc0')}
    img = Image.new('RGBA', (32, 16), CLEAR)
    wide = (1.15, 1.95, 2.45, 2.45, 2.0, 1.45, 0.95, 0.55)                            # from the foot to the tip
    leans = (0.0, 0.0, 0.05, 0.15, 0.35, 0.6, 0.9, 1.2)
    from px import rgb
    for f, (sway, tall) in enumerate(((0.0, 8), (0.9, 7), (0.25, 8), (-0.9, 7))):
        for row, pal in enumerate((warm, cold)):
            for j in range(tall):
                hw, c = wide[j] * (1.0 if tall == 8 else 1.06), 4.0 + leans[j] * sway
                for x in range(8):
                    d = abs(x + 0.5 - c) / hw
                    if d > 1.0:
                        continue
                    part = 'foot' if j == 0 or j == 1 and d > 0.72 else 'core' if d < 0.52 and 1 <= j <= 3 else 'mid' if d < 0.80 and j <= 5 else 'edge'
                    tone = pal[part][0 if x + 0.5 < c + 0.3 else 1]
                    img.putpixel((f * 8 + x, row * 8 + 7 - j), rgb(tone)[:3] + (215 if part == 'foot' else 235 if part == 'edge' else 255,))
    save(img, 'entity/hollow_flame.png')

@made
def watch_candle():
    """A thick candle of honey wax, not lit yet, with a dream's thread for a wick; and three times the thread is wound round it, a third of the night apart."""
    img = draw({'w': Part(HONEY, rod(-45), lo=3, hi=7, line=(0, 1, 3)), 'e': Part(HONEY, rod(-45), lo=6, hi=8, line=(1, 2, 4))}, '''
................
................
................
........#.......
.......#e#......
......#wwe#.....
.....#wwwwe#....
....#wwwww#.....
...#wwwww#......
..#wwwww#.......
.#wwwww#........
..#www#.........
...#w#..........
....#...........
................
................
''')
    for x in range(16):
        for y in range(16):
            if 11 <= x + y <= 17 and x - y in (1, -3, -7):
                img.putpixel((x, y), THREAD[(3, 0, 5, 0, 3, 0, 1)[x + y - 11]])
    for (x, y), t in zip(((10, 4), (11, 3), (12, 3), (13, 2), (13, 1)), (3, 5, 4, 6, 4)):
        img.putpixel((x, y), THREAD[t])
    return img

def shorter(by):
    """The same candle when so much of it is gone, in pixels along the slope of it: its wick sits lower, and of the three turns of thread the upper ones have burnt with it."""
    from PIL import Image
    whole, img = watch_candle(), Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            c = whole.getpixel((x, y))
            if not c[3]:
                continue
            # (the head of it is taken along as it is; from the foot what is under the head now is left out)
            if x - y >= 2:
                q = (x - by, y + by)
            elif x - y < 2 - 2 * by:
                q = (x, y)
            else:
                continue
            img.putpixel((q[0] + by // 2, q[1] - by // 2), c)
    return img

@made
def watch_candle_worn():
    return shorter(2)

@made
def watch_candle_stub():
    return shorter(4)

if __name__ == '__main__':
    for n in sys.argv[1:] or list(MADE):
        img = MADE[n]()
        if img:
            save(img, 'item/%s.png' % n)
