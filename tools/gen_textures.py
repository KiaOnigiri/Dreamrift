#!/usr/bin/env python3
"""Draws every texture of the mod. Small icons are drawn by hand as rows of letters; surfaces and creatures are painted by rule."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image, ImageFilter
from px import PAL, sprite, save, mix, ramp, noise_grid, quantize, surface, box_uv, sheet, rgb

ITEMS = {}
def it(name, rows):
    ITEMS[name] = sprite(rows, name)

it('dream', '''
................
.......A........
.......B........
......CAC.......
......BAB.......
...C.CBABC.C....
....BBAAABB.....
.ABAAAAAAAAABA..
....BBAAABB.....
...C.CBABC.C....
......BAB.......
......CAC.......
.......B........
.......A....A...
...........ABA..
............A...
''')
it('dream_pollen', '''
................
................
.....B....A.....
..A.....C.......
......BB....B...
....BBABB.......
...BAABAABC..A..
..CBABBBABBC....
..BABBCBBABB....
.CBBBABBBBABC...
.DCBBBBCBBBCD...
..DDCCCCCCDD....
....DDDDDD......
................
................
................
''')
it('sleep_core', '''
................
......kkkk......
....kkbaabkk....
...kbaabbccbk...
..kbabbccccdk...
..kabbccAcddk...
.kabbccABAcddk..
.kbbcccAAAcdek..
.kbcccdcAcddek..
..kccdddcddeek..
..kcdddddeeek...
...kdddeeefk....
....kdeeefk.....
.....kkefk......
.......kk.......
................
''')
it('tangled_thread', '''
................
................
....NN...MM.....
...N..NMM..M....
..M.NNMLNN..M...
..MNM.NLM.N.M...
...MLMNNLMNM....
..NLM.MLNL.N....
.N.MNLMNMMLN....
.M.LMN.LNLM.N...
..MNLLMNML..M...
...MMLNLMNMM....
....LMMLL.......
......L...M.....
................
................
''')
it('sleepy_sand', '''
................
................
......kkkk......
.....kTssTk.....
......kddk......
.....kdccdk.....
....kTssssTk....
...kTsSSSssTk...
...ksSSSSSstk...
..kTsSSSSsssTk..
..kTssSSssstTk..
..kTsssssssttk..
...kTtsssttTk...
....kkTTTTkk....
......kkkk......
................
''')
VIAL = '''
................
......kkkk......
......kUuk......
......kUuk......
.....kkxxkk.....
.....kxhxxk.....
....kxhxxxxk....
...kxhxxxxxxk...
...kxhxxxxxxk...
...kxxxxxxxxk...
...kxxxxxxxyk...
...kxxxxxxyyk...
....kxxxxyyk....
.....kkkkkk.....
................
................
'''
def vial(level):
    rows = VIAL.strip('\n').split('\n')
    first = {0: 99, 1: 11, 2: 9, 3: 6}[level]
    out = []
    for y, r in enumerate(rows):
        if y >= first and y <= 12:
            inner = ''.join(('A' if y == first else 'B' if c in 'xh' else 'C') if c in 'xyh' else c for c in r)
            out.append(inner)
        else:
            out.append(r)
    return '\n'.join(out)
it('dream_vial', vial(0)); it('dream_vial_1', vial(1)); it('dream_vial_2', vial(2)); it('dream_vial_3', vial(3))
it('travel_pillow', '''
................
................
................
....kkkkkkkk....
..kkoOOOOOOokk..
.koOOoooooOOook.
.kOobbbbbbbboOk.
.kOooooooooooPk.
.kOobbbbbbbboPk.
.koooooooooooPk.
.kPoobbbbbbooPk.
..kPPooooooPPk..
...kkPPPPPPkk...
.....kkkkkk.....
................
................
''')
it('sonnik', '''
................
...kkkkkkkkkk...
..kdccccccccdk..
..kdcbbbbbbcdkY.
..kdcbbABbbcdkY.
..kdcbABbbbcdkX.
..kdcbABbbbcdkY.
..kdcbbABAbcdkX.
..kdcbbbAbbcdkY.
..kdcbbbbbbcdkX.
..kdccccccccdkY.
..kdddddCCdddkX.
..keeeeeCCeeekY.
..kXYXYXYXYXYXk.
...kkkkkkkkkkk..
................
''')
it('sonnik_page', '''
................
...kkkkkkkkk....
..kYYYYYYYYXk...
..kYZZZZYYYYXk..
..kYYYYYYCBYXk..
..kYZZZZZYBAXk..
..kYYYYYYYCBXk..
..kYZZZZZZYYXk..
..kYYYYYYYYYXk..
..kYZZZZYZZYXk..
..kYYYYYYYYYXk..
..kYZZZZZZYYXk..
..kYYYYYYYYXXk..
..kXXXXXXXXXk...
...kkkkkkkkk....
................
''')
it('caught_moth', '''
................
................
..kk........kk..
.kBAk..kk..kABk.
.kABBkkcckkBBAk.
.kBCBAkcckABCBk.
..kBAAkcckAABk..
..kCBBkddkBBCk..
...kkbkddkbkk...
..kbabkddkbabk..
..kbcbkeekbcbk..
...kbbk..kbbk...
....kk....kk....
................
................
................
''')
it('invigorating_brew', '''
.......o........
......o..o......
.......o........
......kkkk......
......kWwk......
.....kkxxkk.....
.....kxhxxk.....
....kxhxxxxk....
...kUUUUUUUUk...
...kUmUUUUuuk...
...kUUUUUUuuk...
...kUUUUuuuuk...
....kuuuuuuk....
.....kkkkkk.....
................
................
''')
it('moth_net', '''
................
........kkkkk...
.......kOoOoOk..
......kOoOoOoOk.
......koOoOoOok.
......kOoOoOoOk.
......koOoOoPk..
.....kwkoOoPk...
....kWwkkkkk....
...kWwk.........
..kWwk..........
.kWwk...........
kWwk............
kwk.............
.k..............
................
''')
it('hand_bell', '''
................
.......kk.......
......kWwk......
......kWwk......
......kwVk......
.....kkBBkk.....
....kBABBCCk....
....kABBBBCk....
...kBABBBBCDk...
...kABBBBBCDk...
..kBABBBBBCCDk..
..kABBBBBBCCDk..
..kkkkkkkkkkkk..
......kCDk......
.......kk.......
................
''')
it('dreamer_headboard', '''
................
..kkkkkkkkkkkk..
.kWwwwwwwwwwwVk.
.kwVVVVVVVVVVvk.
.kwVbbVVVVbbVvk.
.kwVbVVAAVVbVvk.
.kwVVVABCAVVVvk.
.kwVVABVVBAVVvk.
.kwVVACVVVAVVvk.
.kwVVVACVAVVVvk.
.kwVbVVAAVVbVvk.
.kwVbbVVVVbbVvk.
.kwVVVVVVVVVVvk.
.kVvvvvvvvvvvvk.
..kkkkkkkkkkkk..
................
''')
it('moth_lantern', '''
................
......kkkk......
.....kIHHIk.....
......kIIk......
....kkkkkkkk....
....kIxxxxIk....
....kxxBAxxk....
....kxBABAxk....
....kxABBBxk....
....kxxBbxxk....
....kxxbxbxk....
....kIxxxxIk....
....kkkkkkkk....
.....kJIIJk.....
......kkkk......
................
''')
it('sleep_hourglass', '''
................
...kkkkkkkkkk...
...kCBBBBBBDk...
....kkkkkkkk....
....kxSSSSxk....
....kxsSSsxk....
.....kxssxk.....
......kxsk......
......kxsk......
.....kxxsxk.....
....kxxsSxxk....
....kxsSSSxk....
....kkkkkkkk....
...kCBBBBBBDk...
...kkkkkkkkkk...
................
''')
it('alarm_clock', '''
................
..kkk......kkk..
.kmnnk.kk.knnmk.
.knnkkkCDkkknnk.
..kkmmmmmmmmkk..
..kmYYYYYYYYnk..
.kmYYYYkYYYYYnk.
.kmYYYYkYYYYYnk.
.kmYYYYkkkYYYnk.
.kmYYYYYYYYYYnk.
.kmYYYYYYYYYYnk.
..kmYYYYYYYYnk..
..kknnnnnnnnkk..
..kk.kkkkkk.kk..
................
................
''')
it('dream_spindle', '''
................
.............kk.
............kWwk
...........kWwk.
..........kNMk..
.........kNbMLk.
........kNbAbMk.
.......kNbABbLk.
......kMbABbLk..
.....kLMbbbLk...
......kLMMLk....
.....kWkkkk.....
....kWwk........
...kWwk.........
..kwk...........
...k............
''')
it('dream_fragment', '''
................
................
....kkk..kk.....
...kbbakkabk....
..kbaabbaaack...
..kabAbbbbcck...
.kbbbbbbAbcdk...
.kabbbAbbbcdk...
..kbbbbbbccdk...
..kbbAbbbcddk...
...kbbbbccdk....
...kcbbccdkk....
....kccdkk......
.....kkk........
................
................
''')
it('villager_token', '''
................
................
.....kkkkkk.....
....kCBBBBCk....
...kCBFFFFBCk...
..kCBFFjjFFBCk..
..kBFFjFFjFFBk..
..kBFjFFFFjFBk..
..kBFjFFFFjFBk..
..kBFFjFFjFFDk..
..kCBFFjjFFBDk..
...kCBFFFFBDk...
....kCDDDDDk....
.....kkkkkk.....
................
................
''')
for name, img in ITEMS.items():
    save(img, f'item/{name}.png')

# ------------------------------------------------------------------ effect icons, 18 x 18
EFFECTS = {}
EFFECTS['drowsiness'] = sprite('''
..................
..................
..................
....kkkkkkkkkk....
..kkddddddddddkk..
.kddccccccccccddk.
kdcccccccccccccdk.
kbbbbbbbbbbbbbbbk.
kaOOOOkkkkOOOOOak.
.kaOOOkffkOOOOak..
..kkaOOkkOOOakk...
....kkaaaaakk.....
......kkkkk.......
..................
..............A...
.............ABA..
..............A...
..................
''', 'drowsiness')
EFFECTS['sleep'] = sprite('''
..................
..........kkkkkk..
.........kAAAAAk..
....kkk...kkkAk...
..kkBBBkk...kAk...
.kBBAAkk...kAkkk..
.kBAAk....kAAAAk..
kBAAk.....kkkkkk..
kBAAk.............
kBAAk.......kkkk..
kBBAAk......kBBk..
.kBAAAkk.....kBk..
.kBBAAAAkkkkkBk...
..kBBAAAAAABBkkk..
...kkBBBBBBkkBBk..
.....kkkkkk.kkkk..
..................
..................
''', 'sleep')
EFFECTS['vigor'] = sprite('''
..................
........kk........
...k....BAk...k...
..kBk...BAk..kBk..
...kBk.kkkk.kBk...
....kkkBAABkkk....
....kBAAAAAABk....
.kkkBAAAAAAAABkkk.
kBBBAAAAAAAAAABBBk
.kkkBAAAAAAAABkkk.
....kBAAAAAABk....
....kkkBAABkkk....
...kBk.kkkk.kBk...
..kBk...BAk..kBk..
...k....BAk...k...
........kk........
..................
..................
''', 'vigor')
EFFECTS['weariness'] = sprite('''
..................
.....kkkkkkkk.....
...kkHHHHHHHHkk...
..kHHGGHHHkHHIIk..
.kHGGHHHHkHHHHIIk.
.kHGHHHHkkHHHHHIk.
kHHHHHHkHHHHHHHIIk
kHHHkkkkHHkkkHHIIk
kHHHHHHHHHHHHHHIIk
kHHHHHHHHkHHHHHIIk
kHHHHHHHkkHHHHIIJk
.kHHHkkkkkkkHHIIk.
.kHIHHHHHHHHHIIJk.
..kIIHHHHHHIIIJk..
...kkIIIIIIJJkk...
.....kkkkkkkk.....
..................
..................
''', 'weariness')
for name, img in EFFECTS.items():
    save(img, f'mob_effect/{name}.png')

# ------------------------------------------------------------------ blocks
VIOLET_STONE = [rgb('6a5a94'), rgb('8478ad'), rgb('9d93c2'), rgb('b3abd3'), rgb('c8c1e2')]
dreamstone = surface(16, 16, 11, VIOLET_STONE, scale=4, steps=5, speck=rgb('efe3ff'), speck_chance=0.02)
save(dreamstone, 'block/dreamstone.png')
cloud = surface(16, 16, 23, [rgb('c5cde0'), rgb('dfe5f2'), rgb('f2f5fb'), rgb('ffffff')], scale=8, steps=4)
save(cloud, 'block/cloud_wool.png')

def glaze():
    n = noise_grid(16, 16, 5, scale=8)
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = n[y][x]
            edge = x in (0, 15) or y in (0, 15)
            c = ramp([rgb('ffb52e'), rgb('ffd257'), rgb('ffee9c')], quantize(v, 4))
            a = 235 if edge else 170 + int(quantize(v, 4) * 60)
            px[x, y] = (c[0], c[1], c[2], a)
    for x, y in [(3, 4), (4, 4), (11, 9), (12, 10), (6, 12), (9, 3)]:
        px[x, y] = (255, 255, 240, 235)
    return img
save(glaze(), 'block/dream_glaze.png')

def lode():
    img = dreamstone.copy()
    px = img.load()
    crystals = [(3, 3), (10, 2), (6, 8), (12, 10), (2, 12), (9, 13)]
    for cx, cy in crystals:
        for dx, dy, c in [(0, 0, 'A'), (1, 0, 'B'), (0, 1, 'B'), (1, 1, 'C'), (-1, 0, 'C'), (0, -1, 'B'), (2, 1, 'D'), (1, 2, 'D')]:
            x, y = (cx + dx) % 16, (cy + dy) % 16
            px[x, y] = PAL[c]
    return img
save(lode(), 'block/dream_lode.png')

def wood(seed, dark=False):
    cols = [rgb('4a301b'), rgb('6e4a2a'), rgb('94683e'), rgb('b98a5a')]
    if dark:
        cols = [rgb('3a2515'), rgb('573820'), rgb('7a5433'), rgb('94683e')]
    rnd = random.Random(seed)
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    for y in range(16):
        base = 0.55 + 0.25 * math.sin(y * 1.3 + seed) + rnd.uniform(-0.08, 0.08)
        for x in range(16):
            v = base + rnd.uniform(-0.12, 0.12)
            if y % 8 == 7:
                v -= 0.35
            px[x, y] = ramp(cols, quantize(max(0, min(1, v)), 4))
    return img
save(wood(3), 'block/headboard_side.png')
save(wood(8, True), 'block/headboard_back.png')

CARVING = '''
................
................
..11........11..
..1..........1..
......2222......
.....23..32.....
....23....32....
....2..44..2....
....2..44..2....
....23....32....
.....23..32.....
......2222......
..1..........1..
..11........11..
................
................
'''.strip('\n').split('\n')
def headboard(lit):
    img = wood(5, True)
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = CARVING[y][x]
            if c == '.':
                continue
            if lit:
                px[x, y] = {'1': PAL['b'], '2': PAL['B'], '3': PAL['A'], '4': PAL['A']}[c]
            else:
                px[x, y] = {'1': rgb('4b3a6b'), '2': rgb('3a2515'), '3': rgb('2c1b0f'), '4': rgb('573820')}[c]
    return img
save(headboard(False), 'block/headboard_front.png')
save(headboard(True), 'block/headboard_front_lit.png')

def lantern():
    # the layout of the game's own lantern: body sides at (0,2)-(6,9), top and bottom at (0,9)-(6,15), cap at (1,0)-(5,2) and (1,10)-(5,14), chain at (11,1)-(16,12)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    iron, dark, glass, glow, core = PAL['I'], PAL['J'], rgb('ffe9a8'), PAL['B'], PAL['A']
    for y in range(2, 9):
        for x in range(0, 6):
            px[x, y] = iron if x in (0, 5) or y in (2, 8) else glass
    for (x, y), c in {(2, 4): glow, (3, 4): core, (2, 5): core, (3, 5): glow, (1, 5): PAL['b'], (4, 5): PAL['b'], (2, 6): PAL['c'], (3, 6): PAL['c'], (1, 4): PAL['B'], (4, 4): PAL['B']}.items():
        px[x, y] = c
    for y in range(9, 15):
        for x in range(0, 6):
            px[x, y] = dark if x in (0, 5) or y in (9, 14) else iron
    for y in range(0, 2):
        for x in range(1, 5):
            px[x, y] = iron if y == 0 else dark
    for y in range(1, 12):
        for x in range(11, 16):
            if (x + y) % 2 == 0:
                px[x, y] = dark if x % 2 else iron
    return img
save(lantern(), 'block/moth_lantern.png')

def hourglass_frame():
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(0, 2):
        for x in range(0, 8):
            px[x, y] = PAL['B'] if y == 0 else PAL['D']
    px[0, 0] = PAL['A']
    for y in range(0, 8):
        px[8, y] = PAL['C'] if y % 3 else PAL['B']
    for y in range(8, 16):
        for x in range(0, 8):
            edge = x in (0, 7) or y in (8, 15)
            px[x, y] = PAL['D'] if edge else PAL['B'] if (x + y) % 5 else PAL['A']
        for x in range(8, 16):
            edge = x in (8, 15) or y in (8, 15)
            px[x, y] = PAL['E'] if edge else PAL['D']
    return img
save(hourglass_frame(), 'block/hourglass_frame.png')

def hourglass_glass(setting):
    # each half of the sheet is one face of the bulbs: 8 wide, 16 tall, with the waist in the middle
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    top = {0: 0, 1: 2, 2: 4, 3: 6}[setting]     # how much sand is still above
    for half in (0, 8):
        for y in range(16):
            t = abs(y - 7.5) / 7.5
            halfw = 0.6 + 3.4 * (t ** 0.8)
            for x in range(8):
                dist = abs(x - 3.5)
                if dist <= halfw:
                    rim = dist > halfw - 1.0
                    c = (223, 243, 245, 200) if rim else (223, 243, 245, 70)
                    if not rim:
                        if y < 8 and y >= 8 - top:
                            c = PAL['S'] if (x + y) % 3 else PAL['s']
                        if y >= 8 and y >= 15 - (6 - top) - (0 if setting else 1):
                            c = PAL['s'] if (x + y) % 3 else PAL['T']
                        if 6 <= y <= 9 and setting > 0 and x in (3, 4):
                            c = PAL['S']
                    px[half + x, y] = c
    return img
for i in range(4):
    save(hourglass_glass(i), f'block/hourglass_glass_{i}.png')

def alarm(on):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    cu, cd, face = PAL['m'], PAL['n'], PAL['Y']
    for y in range(8):
        for x in range(8):
            r = math.hypot(x - 3.5, y - 3.5)
            px[x, y] = cd if x in (0, 7) or y in (0, 7) else face if r < 3.2 else cu
            px[8 + x, y] = cd if x in (0, 7) or y in (0, 7) else cu if (x + y) % 4 else cd
    for (x, y) in [(3, 2), (3, 3), (4, 4), (5, 4), (3, 4)]:
        px[x, y] = PAL['k'] if not on else PAL['r']
    for y in range(8, 16):
        for x in range(0, 6):
            px[x, y] = cd if x in (0, 5) or y in (8, 15) else cu
    for y in range(8, 14):
        for x in range(6, 14):
            px[x, y] = cd if x in (6, 13) or y in (8, 13) else cu
    bell_a, bell_b = (PAL['A'], PAL['B']) if on else (PAL['B'], PAL['C'])
    for y in range(8, 10):
        for x in range(14, 16):
            px[x, y] = bell_a if y == 8 else bell_b
    for y in range(14, 16):
        for x in range(12, 16):
            px[x, y] = bell_a if y == 14 else bell_b
        for x in range(6, 9):
            px[x, y] = bell_a
    for y in range(10, 13):
        px[14, y] = PAL['J']
    return img
save(alarm(False), 'block/alarm_clock.png')
save(alarm(True), 'block/alarm_clock_on.png')

STONE = [rgb('4b4b57'), rgb('70707c'), rgb('9a9aa6'), rgb('b4b4c0')]
def stone_bed_top():
    img = surface(16, 16, 31, STONE, scale=4, steps=4)
    px = img.load()
    for x in range(16):
        px[x, 0] = STONE[0]; px[x, 15] = STONE[0]
    for y in range(16):
        px[0, y] = STONE[0]; px[15, y] = STONE[0]
    # the hollow worn by sleepers, and a moon cut at the head
    for y in range(4, 14):
        for x in range(3, 13):
            if 3 < x < 12 and 4 < y < 13:
                px[x, y] = mix(px[x, y], STONE[0], 0.35)
    for (x, y) in [(7, 1), (8, 1), (6, 2), (6, 3), (7, 3), (8, 3)]:
        px[x, y] = PAL['b']
    return img
def stone_bed_side():
    img = surface(16, 16, 37, STONE, scale=4, steps=4)
    px = img.load()
    for x in range(16):
        px[x, 7] = STONE[3]
        px[x, 8] = STONE[0]
        px[x, 15] = STONE[0]
    for x in (0, 5, 10, 15):
        for y in range(9, 15):
            px[x, y] = STONE[0]
    return img
save(stone_bed_top(), 'block/stone_bed_top.png')
save(stone_bed_side(), 'block/stone_bed_side.png')

# ------------------------------------------------------------------ creatures
def moth_texture():
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    def body(face, x, y, w, h):
        return PAL['c'] if (x + y) % 2 else PAL['d']
    box_uv(img, 0, 0, 2, 2, 5, body)
    box_uv(img, 0, 8, 2, 2, 2, lambda f, x, y, w, h: PAL['e'] if f != 'front' else (PAL['A'] if y == 0 else PAL['e']))
    px = img.load()
    for x in range(4):                      # antennae: two little curls
        px[x, 13] = PAL['b'] if x in (0, 3) else (0, 0, 0, 0)
        px[x, 14] = PAL['c'] if x in (1, 2) else (0, 0, 0, 0)
        px[4 + x, 13] = px[x, 13]
        px[4 + x, 14] = px[x, 14]
    def wing(ox, oy, w, h, big):
        for y in range(h):
            for x in range(w):
                # the root of the wing is at the right edge of this patch
                t = (w - 1 - x) / (w - 1)
                edge = x == 0 or y == 0 or y == h - 1
                c = ramp([PAL['d'], PAL['c'], PAL['B'], PAL['A']], 1.0 - t * 0.9)
                if edge:
                    c = PAL['e']
                if big and (x, y) in ((2, 2), (3, 2), (2, 3)):
                    c = PAL['a']            # the eye-spot
                if big and (x, y) == (3, 3):
                    c = PAL['f']
                px[ox + x, oy + y] = c
    wing(5, 16, 7, 5, True); wing(12, 16, 7, 5, True)
    wing(4, 22, 5, 4, False); wing(9, 22, 5, 4, False)
    return img
save(moth_texture(), 'entity/dream_moth.png')

def drowser_textures():
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    glow = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    n = noise_grid(64, 64, 77, scale=8)
    cols = [rgb('b8a66e'), rgb('dccf9c'), rgb('f4ecc9'), rgb('ffffff')]
    def puff(alpha):
        def paint(face, x, y, w, h):
            v = n[(y * 3 + hash(face) % 13) % 64][(x * 3 + hash(face) % 7) % 64]
            shade = {'top': 0.15, 'bottom': -0.25}.get(face, 0.0)
            edge = x in (0, w - 1) or y in (0, h - 1)
            c = ramp(cols, quantize(max(0, min(1, v + shade)), 4))
            return (c[0], c[1], c[2], alpha - (50 if edge else 0))
        return paint
    box_uv(img, 0, 0, 10, 8, 10, puff(170))
    box_uv(img, 0, 18, 6, 5, 6, puff(150)); box_uv(img, 24, 18, 6, 5, 6, puff(150))
    box_uv(img, 0, 29, 6, 4, 6, puff(150))
    box_uv(img, 0, 40, 6, 5, 6, puff(130)); box_uv(img, 24, 40, 4, 4, 4, puff(100))
    def light(face, x, y, w, h):
        r = math.hypot(x - (w - 1) / 2, y - (h - 1) / 2)
        return PAL['A'] if r < 1.2 else PAL['B']
    box_uv(img, 40, 0, 4, 4, 4, light)
    box_uv(glow, 40, 0, 4, 4, 4, light)
    # the light shows through the front of the cloud as two sleepy slits
    px, gx = img.load(), glow.load()
    for x, y in [(13, 13), (14, 13), (17, 13), (18, 13)]:
        px[x, y] = PAL['B']
        gx[x, y] = PAL['B']
    for x, y in [(13, 14), (14, 14), (17, 14), (18, 14)]:
        px[x, y] = PAL['C']
    return img, glow
dt, dg = drowser_textures()
save(dt, 'entity/drowser.png'); save(dg, 'entity/drowser_glow.png')

def sleepless_textures():
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    eyes = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    n = noise_grid(64, 64, 91, scale=4)
    robe = [rgb('0d0a14'), rgb('1a1326'), rgb('2a2040'), rgb('3a2d58')]
    skin = [rgb('5b5670'), rgb('7d7894'), rgb('a39fb6')]
    def cloth(face, x, y, w, h):
        v = n[(y * 2 + 5) % 64][(x * 2 + hash(face) % 9) % 64]
        fold = 0.12 * math.sin(x * 1.9)
        hem = -0.3 if y >= h - 2 and (x + y) % 2 else 0.0
        return ramp(robe, quantize(max(0, min(1, v * 0.8 + 0.1 + fold + hem)), 4))
    def head(face, x, y, w, h):
        if face == 'front':
            return ramp(skin, quantize(n[y][x] * 0.9, 3))
        return cloth(face, x, y, w, h)
    box_uv(img, 0, 0, 8, 8, 8, head)
    def hood(face, x, y, w, h):
        if face == 'front' and 1 <= x <= 6 and 2 <= y <= 7:
            return (0, 0, 0, 0)              # the opening of the hood
        return cloth(face, x, y, w, h)
    box_uv(img, 32, 0, 8, 8, 8, hood)
    box_uv(img, 0, 16, 8, 13, 4, cloth)
    def arm(face, x, y, w, h):
        return ramp(skin, quantize(n[y][x], 3)) if y >= h - 3 and face not in ('top',) else cloth(face, x, y, w, h)
    box_uv(img, 24, 16, 3, 15, 3, arm); box_uv(img, 36, 16, 3, 15, 3, arm)
    box_uv(img, 0, 33, 3, 14, 3, cloth); box_uv(img, 12, 33, 3, 14, 3, cloth)
    # the face: two great round eyes that are a lantern, and nothing else
    px, ex = img.load(), eyes.load()
    fx, fy = 8, 8
    EYES = ['........', '........', '.BB..BB.', 'BAABBAAB', 'BAABBAAB', '.BB..BB.', '........', '...kk...']
    for y, row in enumerate(EYES):
        for x, c in enumerate(row):
            if c in 'AB':
                px[fx + x, fy + y] = PAL[c]
                ex[fx + x, fy + y] = PAL[c]
            elif c == 'k':
                px[fx + x, fy + y] = PAL['z']
    return img, eyes
st, se = sleepless_textures()
save(st, 'entity/sleepless.png'); save(se, 'entity/sleepless_eyes.png')

def mote():
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    px = img.load()
    for y in range(32):
        for x in range(32):
            r = math.hypot(x - 15.5, y - 15.5) / 15.5
            if r < 1.0:
                a = (1.0 - r) ** 2.2
                px[x, y] = (255, 226, 140, int(a * 235))
            dx, dy = abs(x - 15.5), abs(y - 15.5)
            star = max(0.0, 1.0 - (dx * dy) / 9.0 - (dx + dy) / 17.0)
            core = max(0.0, 1.0 - math.hypot(dx, dy) / 5.0)
            v = max(star, core)
            if v > 0.02:
                c = ramp([rgb('ffb84a'), rgb('ffe08a'), rgb('ffffff')], v)
                px[32 + x, y] = (c[0], c[1], c[2], int(min(1.0, v * 1.6) * 255))
    return img
save(mote(), 'entity/dream_mote.png')

# ------------------------------------------------------------------ particles, 8 x 8
def dust(name, cols, frames):
    for i in range(frames):
        img = Image.new('RGBA', (8, 8), (0, 0, 0, 0))
        px = img.load()
        r = 0.9 + (frames - 1 - i) * 0.6
        for y in range(8):
            for x in range(8):
                d = math.hypot(x - 3.5, y - 3.5)
                if d <= r:
                    px[x, y] = cols[0] if d < r * 0.45 else cols[1]
                elif d <= r + 0.8:
                    px[x, y] = (cols[2][0], cols[2][1], cols[2][2], 120)
        save(img, f'particle/{name}_{i}.png')
dust('dream_dust', [PAL['A'], PAL['B'], PAL['C']], 4)
dust('nightmare_dust', [PAL['r'], PAL['Q'], PAL['q']], 4)
def sand_cloud():
    for i in range(4):
        rnd = random.Random(40 + i)
        img = Image.new('RGBA', (8, 8), (0, 0, 0, 0))
        px = img.load()
        for y in range(8):
            for x in range(8):
                d = math.hypot(x - 3.5, y - 3.5)
                if d < 3.6 - i * 0.3 and rnd.random() < 0.85 - i * 0.12:
                    c = PAL['S'] if rnd.random() < 0.5 else PAL['s']
                    px[x, y] = (c[0], c[1], c[2], 200 - i * 35)
        save(img, f'particle/sand_cloud_{i}.png')
sand_cloud()
ZS = ['''
........
.aaaaa..
....a...
...a....
..a.....
.aaaaa..
........
........
''', '''
........
........
..bbbb..
....b...
...b....
..bbbb..
........
........
''', '''
........
........
........
...ccc..
....c...
...ccc..
........
........
''']
for i, z in enumerate(ZS):
    save(sprite(z, 'zzz'), f'particle/zzz_{i}.png')
rain = Image.new('RGBA', (8, 8), (0, 0, 0, 0))
for y in range(8):
    rain.putpixel((3, y), (157, 183, 232, 60 + y * 24))
    rain.putpixel((4, y), (233, 222, 250, 40 + y * 20))
save(rain, 'particle/rising_rain_0.png')
for i in range(3):
    img = Image.new('RGBA', (8, 8), (0, 0, 0, 0))
    cols = [rgb('ffd966'), rgb('b9a2e8'), rgb('9db7e8'), rgb('ff8a7a')]
    for k in range(8 - i * 2):
        x = k + i
        y = 7 - x + (1 if k % 3 == 0 else 0)
        if 0 <= y < 8:
            c = cols[(k + i) % 4]
            img.putpixel((x, y), (c[0], c[1], c[2], 230 - i * 50))
            if y + 1 < 8:
                img.putpixel((x, y + 1), (255, 255, 255, 110 - i * 30))
    save(img, f'particle/edge_shard_{i}.png')

# ------------------------------------------------------------------ the sky of dreams
def moon():
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    px = img.load()
    n = noise_grid(32, 32, 9, scale=8)
    for y in range(32):
        for x in range(32):
            d = math.hypot(x - 15.5, y - 15.5)
            if d <= 13.5:
                lit = 0.72 + 0.28 * ((15.5 - x) + (15.5 - y)) / 31.0 + (n[y][x] - 0.5) * 0.25
                px[x, y] = ramp([rgb('b9a2e8'), rgb('e9defa'), rgb('fff6c8'), rgb('ffffff')], quantize(max(0, min(1, lit)), 5))
    for cx, cy, r in [(10, 11, 3.0), (20, 17, 2.2), (13, 21, 1.6), (21, 9, 1.4)]:
        for y in range(32):
            for x in range(32):
                d = math.hypot(x - cx, y - cy)
                if d <= r and px[x, y][3]:
                    px[x, y] = mix(px[x, y], rgb('8c6bd1'), 0.3 if d < r - 0.8 else 0.5)
    return img
save(moon(), 'environment/dream_moon.png')
halo = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
for y in range(64):
    for x in range(64):
        r = math.hypot(x - 31.5, y - 31.5) / 31.5
        if r < 1.0:
            halo.putpixel((x, y), (233, 222, 250, int(((1.0 - r) ** 2.4) * 255)))
save(halo, 'environment/moon_halo.png')
bead = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y in range(16):
    for x in range(16):
        r = math.hypot(x - 7.5, y - 7.5) / 7.5
        if r < 1.0:
            bead.putpixel((x, y), (255, 255, 255, int(min(1.0, (1.0 - r) * 2.2) * 255)))
save(bead, 'environment/moon_bead.png')

# ------------------------------------------------------------------ screens
vig = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
for y in range(256):
    for x in range(256):
        dx, dy = (x - 127.5) / 127.5, (y - 127.5) / 127.5
        r = math.sqrt(dx * dx * 0.8 + dy * dy * 1.25)
        a = max(0.0, min(1.0, (r - 0.45) / 0.75))
        vig.putpixel((x, y), (16, 10, 36, int((a ** 1.5) * 245)))
save(vig, 'gui/drowsy_vignette.png')

def book():
    img = Image.new('RGBA', (512, 256), (0, 0, 0, 0))
    px = img.load()
    W, H = 292, 180
    n = noise_grid(512, 256, 3, scale=8)
    for y in range(H):
        for x in range(W):
            cover = x < 6 or x >= W - 6 or y < 6 or y >= H - 6
            if cover:
                e = min(x, y, W - 1 - x, H - 1 - y)
                c = [rgb('1e1640'), rgb('37286e'), rgb('5d43a6'), rgb('5d43a6'), rgb('37286e'), rgb('1e1640')][e]
            else:
                v = 0.72 + (n[y][x] - 0.5) * 0.35
                side = abs(x - W / 2)
                if side < 10:
                    v -= (10 - side) / 10 * 0.35          # the gutter
                if x < 12 or x > W - 13 or y < 12 or y > H - 13:
                    v -= 0.08
                c = ramp([rgb('a89468'), rgb('d9c9a0'), rgb('f3e9cf'), rgb('fbf5e3')], quantize(max(0, min(1, v)), 7))
            px[x, y] = c
    for x in range(14, W // 2 - 10):
        if x % 3:
            px[x, 40] = rgb('a89468')
            px[W // 2 + 10 + x - 14, 26] = rgb('a89468')
    gold = rgb('b9742a')
    for cx, cy in [(W // 4, H - 30), (3 * W // 4, H - 14)]:
        pass
    # a small moon in each outer corner of the cover
    for cx, cy in [(3, 3), (W - 4, 3), (3, H - 4), (W - 4, H - 4)]:
        for dx in range(-1, 2):
            for dy in range(-1, 2):
                if abs(dx) + abs(dy) <= 1:
                    px[cx + dx, cy + dy] = rgb('ffd966')
    return img
save(book(), 'gui/sonnik.png')

def icon():
    img = Image.new('RGBA', (128, 128))
    px = img.load()
    rnd = random.Random(5)
    for y in range(128):
        for x in range(128):
            px[x, y] = ramp([rgb('0d0a14'), rgb('1e1640'), rgb('37286e'), rgb('5d43a6')], y / 127 * 0.9)
    for _ in range(70):
        x, y = rnd.randrange(128), rnd.randrange(100)
        px[x, y] = (255, 246, 200, 255)
    m = moon().resize((64, 64), Image.NEAREST)
    img.alpha_composite(m, (52, 14))
    # the rift: a crack of gold light across the lower half
    pts = [(10, 108), (30, 92), (44, 100), (62, 84), (78, 96), (96, 80), (118, 88)]
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        steps = max(abs(x1 - x0), abs(y1 - y0))
        for i in range(steps + 1):
            x = x0 + (x1 - x0) * i // steps
            y = y0 + (y1 - y0) * i // steps
            for w, c in ((3, rgb('e8a93a')), (2, rgb('ffd966')), (0, rgb('fff6c8'))):
                for dy in range(-w, w + 1):
                    if 0 <= y + dy < 128:
                        px[x, y + dy] = c
    return img
save(icon(), '../icon.png')

# ------------------------------------------------------------------ a sheet to look at
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build')
os.makedirs(out, exist_ok=True)
sheet(list(ITEMS.values()) + list(EFFECTS.values()), cols=7, scale=8).save(os.path.join(out, 'sheet_items.png'))
blocks = [Image.open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/dreamrift/textures/block', f)).convert('RGBA')
          for f in sorted(os.listdir(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/dreamrift/textures/block')))]
sheet(blocks, cols=7, scale=8).save(os.path.join(out, 'sheet_blocks.png'))
sheet([moth_texture(), dt, st, mote(), moon()], cols=5, scale=5).save(os.path.join(out, 'sheet_entities.png'))
print('textures written')
