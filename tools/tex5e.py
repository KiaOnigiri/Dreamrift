#!/usr/bin/env python3
"""The textures of the fifth stage, fourth part: the workbench, the things for the plane, the rapids, the things of ripe onirite."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, box_uv, sheet, rgb, OUT

T = (0, 0, 0, 0)
ITEMS, BLOCKS, MISC = {}, {}, {}

def draw(rows, pal):
    rows = rows.strip('\n').split('\n')
    for i, r in enumerate(rows):
        if len(r) != len(rows[0]):
            raise SystemExit(f'row {i} is {len(r)} wide: {r!r}')
    img = Image.new('RGBA', (len(rows[0]), len(rows)), T)
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                px[x, y] = rgb(pal[ch])
    return img

def old(name):
    return Image.open(os.path.join(OUT, name)).convert('RGBA')

P = {'k': '1a1326', 'a': '6a5a96', 'b': '8f7fc0', 'c': 'b3a4de', 'e': 'd9cff2', 'W': 'cdbfe8', 'w': '9d8fc0', 'v': '6f6690', 'G': 'ffe08a', 'g': 'c9a227', 'y': 'fff6c8',
     'M': '9db7e8', 'm': '5f7fc4', 'L': 'd6e6ff', 'O': 'ffffff', 'o': 'e1e6f5', 'p': 'b9c2dc', 'C': '6fe3d8', 'T': '2aa7a7', 't': '167a7c'}

ITEMS['dreamstone_pickaxe'] = draw('''
................
......kkkkk.....
.....kbcccek....
....kbck.kcek...
.....kk.kwkcek..
.......kwWkkcek.
......kwWk..kck.
.....kwWk...kbk.
....kwWk....kbk.
...kwWk......k..
..kwWk..........
.kwWk...........
kvWk............
kvk.............
.k..............
................''', P)
ITEMS['dreamer_chalk'] = draw('''
................
................
...........kk...
..........kyGk..
.........keeyk..
........keeOk...
.......keeOk....
......keeOk.....
.....kceOk......
....kceek.......
...kbcek........
..kbcck.........
..kbbk..........
...kk...........
................
................''', P)
ITEMS['interpreter_monocle'] = draw('''
................
....kkkkk.......
...kGGGGGk......
..kGgLLLgGk.....
.kGgLLMMMgGk....
.kGLLMMMMmGk....
.kGLMMMMmmGk....
.kGLMMMmmmGk....
.kGgMMmmmgGk....
..kGgmmmgGk.....
...kGGGGGkk.....
....kkkkkgk.....
.........kgk....
..........kgk...
...........kgk..
............kk..''', P)
ITEMS['moon_lantern'] = draw('''
................
......kkkk......
.....kg..gk.....
.....kg..gk.....
....kkkkkkkk....
....kWWWWWWk....
...kkkkkkkkkk...
...kwLLLLLLwk...
...kwLMyyMLwk...
...kwLyyyMLwk...
...kwLyyMmLwk...
...kwLMMmmLwk...
...kkkkkkkkkk...
....kWWWWWWk....
.....kkkkkk.....
................''', P)
ITEMS['moon_spool'] = draw('''
................
................
...kkkkkkkkkk...
..kWWWWWWWWWWk..
..kwwwwwwwwwwk..
...kkLMLMLMkk...
...kLMLMLMLLk...
...kMLMLMLMLk..k
...kLMLMLMLMkkLk
...kMLMLMLMLLLk.
...kkLMLMLMkkk..
..kWWWWWWWWWWk..
..kwwwwwwwwwwk..
...kkkkkkkkkk...
................
................''', P)
ITEMS['cloud_boots'] = draw('''
................
................
................
..kkkk....kkkk..
.kOOOOk..kOOOOk.
..kOok....kOok..
..kOok....kOok..
..kOok....kOok..
.kkOokk..kkOokk.
kOOOoopkkOOOoopk
kOoooppkkOoooppk
kooppppkkooppppk
.kkkkkk..kkkkkk.
................
................
................''', P)
ITEMS['raft'] = draw('''
................
................
..kkkkkkkkkkkk..
.kWWWWWWWWWWWWk.
.kwwwwwwwwwwwwk.
.kkOkkkkkkkkOkk.
.kWOWWWWWWWWOWk.
.kwOwwwwwwwwOwk.
.kkOkkkkkkkkOkk.
.kWOWWWWWWWWOWk.
.kwOwwwwwwwwOwk.
.kkOkkkkkkkkOkk.
.kWWWWWWWWWWWWk.
.kwwwwwwwwwwwwk.
..kkkkkkkkkkkk..
................''', P)
ITEMS['dreamer_rod'] = draw('''
................
.............kk.
............kWLk
...........kWkLk
..........kWk.L.
.........kWk..L.
........kWk...L.
.......kWk....L.
......kWk.....L.
.....kWk......L.
....kwk......kGk
...kwk.......kyk
..kvk.........k.
.kvk............
.kk.............
................''', P)
ITEMS['sleep_fish'] = draw('''
................
................
................
......kkkkk.....
....kkMMMMMkk..k
...kMMLLLLMMMkkk
..kMLLLLLLLMmmkm
.kLLkLLLLLMMmmmk
.kLkkLLLLMMMmmmk
..kMLLLLLMMmmkkm
...kMMMMMMmmk..k
....kkmmmmkk....
......kkkkk.....
................
................
................''', P)
ITEMS['memory_fastener'] = draw('''
................
.....kkkkk......
....kCCCCCk.....
...kCyCCCTCk....
...kCCCCTTCk....
...kCCCTTTtk....
....kTTTttk.....
.....kkTkk......
......kgk.......
......kgk.......
......kGk.......
......kgk.......
......kgk.......
.......k........
................
................''', P)
ITEMS['waypost'] = draw('''
................
......kkkk......
.....kLMMLk.....
.....kMyyMk.....
.....kLMMLk.....
......kkkk......
..kkkkkWwkkkkk..
..kWWWWWWWWWWWk.
..kWkWkkWkWkWWk.
..kwwwwwwwwwwwk.
..kkkkkWwkkkkk..
......kWwk......
......kWwk......
......kWwk......
......kWwk......
......kkkk......''', P)

# ---------------------------------------------------------------- blocks
PLANKS, LOG, STONE = old('block/sleep_planks.png'), old('block/sleep_log.png'), old('block/dreamstone.png')

def workbench_side():
    img = PLANKS.copy()
    px = img.load()
    for x in range(16):
        px[x, 0] = rgb('f2ebfb')
        px[x, 3] = rgb('6f6690')
        px[x, 12] = rgb('e8def6')
        px[x, 13] = rgb('6f6690')
    for x in (2, 13):
        px[x, 1] = rgb('c9a227'); px[x, 2] = rgb('ffe08a')
    return img
BLOCKS['workbench_side'] = workbench_side()
def workbench_top(on):
    img = PLANKS.copy()
    px = img.load()
    line = rgb('fff6c8') if on else rgb('9d8fc0')
    glow = rgb('ffe08a') if on else rgb('b3a4de')
    for i in range(16):
        for (x, y) in ((i, 0), (i, 15), (0, i), (15, i)):
            px[x, y] = rgb('6f6690')
    # a ring scored into the top, with four marks: where the work is laid
    for a in range(48):
        x, y = 7.5 + math.cos(a / 48 * 2 * math.pi) * 4.6, 7.5 + math.sin(a / 48 * 2 * math.pi) * 4.6
        px[int(round(x)), int(round(y))] = line
    for (x, y) in ((7, 2), (8, 2), (7, 13), (8, 13), (2, 7), (2, 8), (13, 7), (13, 8)):
        px[x, y] = glow
    # a chisel and a lump of chalk left lying
    for i in range(4):
        px[3 + i, 12 - i] = rgb('8f7fc0') if i < 2 else rgb('e8ecf5')
    px[11, 4] = rgb('ffffff'); px[12, 4] = rgb('d9cff2'); px[12, 3] = rgb('ffffff')
    if on:
        for (x, y) in ((7, 7), (8, 7), (7, 8), (8, 8)):
            px[x, y] = rgb('fff6c8')
        for (x, y) in ((6, 7), (9, 8), (7, 6), (8, 9)):
            px[x, y] = rgb('ffe08a')
    return img
BLOCKS['workbench_top'] = workbench_top(False); BLOCKS['workbench_top_on'] = workbench_top(True)

def hidden_glaze():
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    n = noise_grid(16, 16, 311, scale=4)
    rnd = random.Random(312)
    for y in range(16):
        for x in range(16):
            v = n[y][x]
            c = ramp([rgb('7fa0e0'), rgb('a9c6f4'), rgb('d6e6ff'), rgb('ffffff')], quantize(v, 5))
            px[x, y] = (c[0], c[1], c[2], 120 + int(v * 90))
            if rnd.random() < 0.05:
                px[x, y] = (255, 255, 255, 235)
    for i in range(16):
        for (x, y) in ((i, 0), (i, 15), (0, i), (15, i)):
            px[x, y] = (214, 230, 255, 215)
    return img
BLOCKS['hidden_glaze'] = hidden_glaze()
def bridge():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    for y in range(16):
        for x in range(16):
            warp, weft = (x + y) % 4 == 0, (x - y) % 4 == 0
            if warp and weft:
                px[x, y] = (255, 255, 255, 240)
            elif warp:
                px[x, y] = (201, 222, 255, 210)
            elif weft:
                px[x, y] = (157, 183, 232, 200)
            else:
                px[x, y] = (120, 150, 220, 70)
    for i in range(16):
        px[i, 0] = px[i, 15] = px[0, i] = px[15, i] = (230, 240, 255, 230)
    return img
BLOCKS['moon_bridge'] = bridge()
def cache(top):
    img = STONE.copy()
    px = img.load()
    seam, lit = rgb('3a2f5c'), rgb('ffe08a')
    if top:
        for i in range(3, 13):
            for (x, y) in ((i, 3), (i, 12), (3, i), (12, i)):
                px[x, y] = seam
        for i in range(4, 12):
            for (x, y) in ((i, 4), (4, i)):
                px[x, y] = rgb('efe3ff')
        for (x, y) in ((7, 7), (8, 7), (7, 8), (8, 8)):
            px[x, y] = lit
        for (x, y) in ((6, 7), (9, 8), (7, 6), (8, 9), (7, 9), (8, 6), (6, 8), (9, 7)):
            px[x, y] = rgb('c9a227')
    else:
        for x in range(16):
            px[x, 4] = seam
            px[x, 5] = rgb('efe3ff') if x % 5 else px[x, 5]
        for (x, y) in ((7, 3), (8, 3), (7, 5), (8, 5), (7, 6), (8, 6)):
            px[x, y] = lit
        px[7, 4] = px[8, 4] = rgb('c9a227')
    return img
BLOCKS['plane_cache_top'] = cache(True); BLOCKS['plane_cache_side'] = cache(False)

def board():
    img = PLANKS.copy()
    px = img.load()
    for x in range(3, 13):
        px[x, 5] = rgb('f2ebfb')
        px[x, 10] = rgb('6f6690')
    # the name, as it looks from a little way off
    for x, y in ((4, 7), (5, 7), (5, 8), (7, 7), (7, 8), (8, 8), (10, 7), (11, 7), (11, 8), (10, 8)):
        px[x, y] = rgb('3a2f5c')
    return img
BLOCKS['waypost_board'] = board()
def lamp():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            px[x, y] = ramp([rgb('fff6c8'), rgb('d6e6ff'), rgb('9db7e8'), rgb('5f7fc4')], d / 8.0)
    for i in range(5, 11):
        for (x, y) in ((i, 5), (i, 10), (5, i), (10, i), (i, 0), (i, 4)):
            px[x, y] = rgb('c9a227')
    for (x, y) in ((7, 7), (8, 7), (7, 8), (8, 8)):
        px[x, y] = rgb('ffffff')
    return img
BLOCKS['waypost_lamp'] = lamp()
def flag(finish):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    for y in range(0, 8):
        for x in range(0, 6):
            if finish:
                c = rgb('ffe08a') if (x // 2 + y // 2) % 2 == 0 else rgb('c9a227')
            else:
                c = rgb('d6e6ff') if (y + (x // 2)) % 4 < 2 else rgb('9db7e8')
            # the free end of the pennant is cut to a swallow tail
            if x == 5 and y in (3, 4, 5):
                continue
            if x == 4 and y == 4:
                continue
            px[x, y] = c
    for x in range(6):
        px[x, 0] = rgb('fff6c8') if finish else rgb('ffffff')
    return img
BLOCKS['rapids_flag_start'] = flag(False); BLOCKS['rapids_flag_finish'] = flag(True)

def chest(kind, part):
    """A casket: 'rapids' of sleep wood banded with gold, 'twin' of dark wood banded with onirite."""
    if kind == 'rapids':
        wood = [rgb('9d8fc0'), rgb('b3a4de'), rgb('cdbfe8'), rgb('dccff0')]
        band, band_lit, dark = rgb('c9a227'), rgb('ffe08a'), rgb('6f6690')
    else:
        wood = [rgb('2c2748'), rgb('3a3360'), rgb('4a4278'), rgb('5c5490')]
        band, band_lit, dark = rgb('2aa7a7'), rgb('6fe3d8'), rgb('1a1326')
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    n = noise_grid(16, 16, 331 if kind == 'rapids' else 337, scale=5)
    for y in range(16):
        for x in range(16):
            c = ramp(wood, quantize(n[y][(x + (y // 4) * 3) % 16] if part != 'top' else n[(y + (x // 4) * 3) % 16][x], 4))
            if (part != 'top' and y % 4 == 3) or (part == 'top' and x % 4 == 3):
                c = dark
            px[x, y] = c
    if part == 'top':
        for i in range(16):
            for (x, y) in ((i, 0), (i, 15), (0, i), (15, i)):
                px[x, y] = band
            for (x, y) in ((i, 7), (i, 8)):
                px[x, y] = band if i not in (0, 15) else band
        for i in range(1, 15):
            px[i, 1] = band_lit
        if kind == 'twin':
            # two crescents turned to each other: the two chests that are one
            for (x, y) in ((4, 3), (3, 4), (3, 5), (4, 6), (11, 9), (12, 10), (12, 11), (11, 12)):
                px[x, y] = band_lit
    else:
        for y in range(16):
            for x in (1, 2, 13, 14):
                px[x, y] = band if x in (1, 14) else band_lit
        for x in range(16):
            px[x, 3] = band
            px[x, 6] = dark
            px[x, 7] = band_lit if part == 'front' else px[x, 7]
        if part == 'front':
            for (x, y) in ((7, 0), (8, 0), (7, 1), (8, 1), (7, 2), (8, 2), (7, 3), (8, 3)):
                px[x, y] = band_lit
            px[7, 2] = px[8, 2] = dark
            if kind == 'twin':
                for (x, y) in ((5, 10), (4, 11), (4, 12), (5, 13), (10, 10), (11, 11), (11, 12), (10, 13)):
                    px[x, y] = band_lit
    return img
for kind in ('rapids', 'twin'):
    for part in ('side', 'front', 'top'):
        BLOCKS[f'{kind}_chest_{part}'] = chest(kind, part)

def pin():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    for y in range(8, 16):
        px[7, y] = rgb('c9a227'); px[8, y] = rgb('ffe08a') if y % 3 else rgb('c9a227')
    for y in range(0, 3):
        for x in range(0, 4):
            px[x, y] = ramp([rgb('6fe3d8'), rgb('2aa7a7'), rgb('167a7c')], (x + y) / 5.0)
    for y in range(0, 4):
        for x in range(4, 8):
            px[x, y] = ramp([rgb('e8fbff'), rgb('6fe3d8'), rgb('2aa7a7')], math.hypot(x - 5.5, y - 1.5) / 2.6)
    return img
BLOCKS['memory_pin'] = pin()
def globe_base():
    img = PLANKS.copy()
    px = img.load()
    for y in range(3, 13):
        for x in range(3, 13):
            d = max(abs(x - 7.5), abs(y - 7.5))
            px[x, y] = rgb('c9a227') if d > 4 else rgb('ffe08a') if d > 3 else ramp([rgb('3a3360'), rgb('2c2748')], d / 3.0)
    for x in range(16):
        px[x, 13] = rgb('ffe08a'); px[x, 14] = rgb('c9a227'); px[x, 15] = rgb('7a4a1e')
    return img
BLOCKS['dream_globe_base'] = globe_base()
def globe_glass():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x - 2, 13 - x, y - 2, 13 - y)
            if edge < 0:
                continue
            px[x, y] = (214, 236, 255, 150) if edge == 0 else (200, 225, 255, 26)
    for i in range(4):
        px[4 + i, 7 - i] = (255, 255, 255, 170)
        px[4 + i, 8 - i] = (255, 255, 255, 90)
    px[11, 11] = px[10, 12] = (255, 255, 255, 110)
    return img
BLOCKS['dream_globe_glass'] = globe_glass()

# ---------------------------------------------------------------- entities and screens
def chalk_mark():
    img = Image.new('RGBA', (32, 32), T)
    px = img.load()
    rnd = random.Random(349)
    def dab(x, y, a):
        if 0 <= x < 32 and 0 <= y < 32:
            # chalk does not lie evenly: crumbs are missing here and there
            if rnd.random() < 0.14:
                return
            px[x, y] = (255, 250, 232, a)
    # the shaft, then the head: it points to the top of the picture
    for y in range(11, 28):
        for x in (14, 15, 16, 17):
            dab(x, y, 235 if x in (15, 16) else 170)
    for i in range(10):
        for t in range(3):
            dab(15 - i, 4 + i + t, 235 if t < 2 else 170)
            dab(16 + i, 4 + i + t, 235 if t < 2 else 170)
    for x in range(12, 20):
        dab(x, 28, 120)
    return img
MISC['entity/chalk_mark'] = chalk_mark()
MISC['entity/dream_bobber'] = draw('''
................
......kkkk......
.....kyyyyk.....
....kyOOyGGk....
...kyOOyGGGgk...
...kyOyGGGggk...
...kkkkkkkkkk...
...kLLMMMMmmk...
...kkkkkkkkkk...
...kGGGGggggk...
....kGGggggk....
.....kggggk.....
......kkkk......
.......kk.......
.......kG.......
................''', P)
def raft():
    img = Image.new('RGBA', (128, 64), T)
    bark = [rgb('8f86b0'), rgb('a39ac4'), rgb('b8b0d6'), rgb('cfc8e6')]
    def log(seed):
        n = noise_grid(64, 8, seed, scale=4)
        def paint(face, x, y, w, h):
            if face in ('front', 'back'):
                r = math.hypot(x - (w - 1) / 2.0, y - (h - 1) / 2.0)
                return rgb('ffe08a') if r < 0.8 else rgb('d2c6ea') if r < 1.6 else rgb('8f86b0')
            # along the log: the grain runs the long way
            across, along = (x, y) if face in ('top', 'bottom') else (y, x)
            v = n[across % 8][along % 64] * 0.6 + (0.4 if across in (1, 2) else 0.0)
            c = ramp(bark, quantize(v, 4))
            if along % 9 == 4 and across != 1:
                c = rgb('6f6690')
            return c
        return paint
    box_uv(img, 0, 0, 4, 4, 26, log(353))
    box_uv(img, 0, 30, 4, 4, 24, log(359))
    def tie(face, x, y, w, h):
        return rgb('ffffff') if (x + y) % 3 == 0 else rgb('d6e6ff') if (x + y) % 3 == 1 else rgb('9db7e8')
    box_uv(img, 60, 0, 23, 1, 3, tie)
    box_uv(img, 60, 4, 23, 1, 3, tie)
    return img
MISC['entity/raft'] = raft()
def gui():
    img = old('gui/station_spinning_wheel.png')
    px = img.load()
    for y in range(14, 30):
        for x in range(80, 96):
            px[x, y] = rgb('cdc4dc')
    img.alpha_composite(BLOCKS['workbench_top_on'], (80, 14))
    return img
MISC['gui/station_workbench'] = gui()
def boots_armor():
    img = Image.new('RGBA', (64, 32), T)
    px = img.load()
    n = noise_grid(16, 16, 367, scale=3)
    def puff(x, y):
        return ramp([rgb('b9c2dc'), rgb('e1e6f5'), rgb('ffffff')], quantize(n[y % 16][x % 16], 3))
    # the leg of the armour sheet: its top at (4,16), its bottom at (8,16), its four sides in the rows below, each four wide
    for y in range(26, 32):
        for x in range(0, 16):
            if y == 26 and (x + 1) % 4 < 2 and x % 3 == 0:
                continue
            px[x, y] = puff(x, y)
    for x in range(0, 16):
        px[x, 31] = rgb('9aa5c0')
    for y in range(16, 20):
        for x in range(8, 12):
            px[x, y] = rgb('b9c2dc')
    return img
ARMOR = boots_armor()

for name, img in ITEMS.items():
    save(img, f'item/{name}.png')
for name, img in BLOCKS.items():
    save(img, f'block/{name}.png')
for name, img in MISC.items():
    save(img, f'{name}.png')
armor = os.path.join(OUT, '..', '..', 'minecraft', 'textures', 'models', 'armor')
os.makedirs(armor, exist_ok=True)
ARMOR.save(os.path.join(armor, 'dreamrift_cloud_layer_1.png'))
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build')
os.makedirs(out, exist_ok=True)
sheet(list(ITEMS.values()) + list(BLOCKS.values()) + [MISC['entity/chalk_mark'], MISC['entity/dream_bobber']], cols=11, scale=8).save(os.path.join(out, 'sheet5e.png'))
print('stage 5e textures written:', len(ITEMS) + len(BLOCKS) + len(MISC) + 1)
