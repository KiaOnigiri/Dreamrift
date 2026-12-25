"""«Under the bed»: what there is in other children's rooms and in the books one goes into: materials, things, stickers.
    python3 tools/bed_tex5.py [part of a name ...]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from tone import tones, blend, at
from skin import _hash
from stuff import N, CLEAR, nz
from bed_tex import DYES, WOODS, METALS, field, lay, ramp, shine

BLOCK, ITEM = {}, {}


def block(*names):
    def deco(f):
        for n in names or (f.__name__,):
            BLOCK[n] = (f, names or (f.__name__,))
        return f
    return deco


def item(*names):
    def deco(f):
        for n in names or (f.__name__,):
            ITEM[n] = (f, names or (f.__name__,))
        return f
    return deco


# ================================================================== what glows
@block('glow_ember')
def glow_ember():
    # coals: a crust that is dark, and what is under it
    r = tones('7a1e10', 'b83a14', 'e8641e', 'f89a34', 'fdd06a', 'fff0b4', n=11)
    return lay(field(lambda x, y: 0.62 + (nz(x, y, 511, 5, 5) - 0.5) * 0.9 + (nz(x, y, 512, 2.4, 2.4) - 0.5) * 0.4), r)


@block('glow_lava')
def glow_lava():
    r = tones('5a2a9a', '8a48c8', 'c070dc', 'e8a0e4', 'fcd4f0', n=9)
    return lay(field(lambda x, y: 0.55 + (nz(x, y, 513, 8, 8) - 0.5) * 0.7 + (nz(x, y, 514, 4, 4) - 0.5) * 0.2), r)


@block('glow_amber')
def glow_amber():
    # silk with a lamp behind it: the threads go down
    r = tones('c06a24', 'dc8c34', 'f0ae50', 'fbce7c', 'ffe8b0', n=9)
    return lay(field(lambda x, y: 0.60 + (0.12 if x % 4 == 1 else -0.10 if x % 4 == 3 else 0.0) + (nz(x, y, 515, 2, 7) - 0.5) * 0.3), r)


@block('glow_flame')
def glow_flame():
    r = tones('f08a5a', 'f8b478', 'fdd8a4', 'fff2d2', 'fffdf4', n=9)
    return lay(field(lambda x, y: 0.70 + (nz(x, y, 516, 5, 5) - 0.5) * 0.4), r)


@block('glow_crystal')
def glow_crystal():
    r = tones('5aa8b0', '86ccd0', 'b0e6e2', 'd8f8f0', 'f8ffff', n=9)
    # facets: planes that meet at edges
    return lay(field(lambda x, y: 0.5 + 0.34 * (((x * 2 + y) // 7 + (x - y * 2) // 9) % 3 - 1) + (0.22 if (x * 2 + y) % 7 == 0 or (x - y * 2) % 9 == 0 else 0.0)), r)


# ================================================================== the books one goes into
# printed paper: flat colours of an old picture book, laid on with a screen of dots, and the paper to be seen through them
PRINT = {
    'white': ('d9d3c4', 'e9e4d6', 'f6f2e7', 'fffdf6'), 'cream': ('c6ae80', 'dcc798', 'ecdcb2', 'f8eecd'), 'grass': ('6f9a44', '86b252', '9cc664', 'b4d97e'), 'leaf': ('2f6440', '3d7a4a', '4d9058', '66a76c'),
    'gray': ('6e6a78', '85818e', '9d99a4', 'b6b2ba'), 'red': ('a02a2c', 'bc3a34', 'd44e40', 'e66a54'), 'rose': ('cf8c84', 'dea298', 'ecb8ac', 'f7cdc0'), 'sky': ('6ca6c4', '84bad2', '9ecee0', 'bae0ea'),
    'sea': ('28598a', '346ca0', '4280b4', '5896c6'), 'gold': ('c08a24', 'd6a032', 'e8b848', 'f6cf6c'), 'bark': ('54341e', '6a4428', '815634', '976a44'), 'night': ('12142c', '1a1e3c', '24294c', '30365e'),
    'orange': ('c25c1e', 'd8722a', 'ea8a3c', 'f7a558'), 'violet': ('5c4488', '7056a0', '866cb6', '9e86ca'), 'sun': ('f0b030', 'f8c648', 'fedb6c', 'fff0a0'), 'lamp': ('f6cc70', 'fbdc90', 'ffecb4', 'fffadc'),
}


def printed(k, seed):
    r = tones(*PRINT[k], n=9)
    img = lay(field(lambda x, y: 0.60 + (nz(x, y, seed, 4, 4) - 0.5) * 0.26 + (nz(x, y, seed + 1, 1.4, 5) - 0.5) * 0.12
                    + (-0.20 if (x % 4 == 1 and y % 4 == 1) or (x % 4 == 3 and y % 4 == 3) else 0.0)), r)
    return img


for _i, _k in enumerate(PRINT):
    BLOCK[f'print_{_k}'] = ((lambda k=_k, i=_i: printed(k, 560 + i * 3)), (f'print_{_k}',))


@block('outline')
def outline():
    # the line itself: a soft pencil, darker here and lighter there
    r = tones('2c2838', '3c384a', '504c60', '6a6678', n=7)
    return lay(field(lambda x, y: 0.40 + (nz(x, y, 571, 3, 3) - 0.5) * 0.8 + (0.25 if _hash(x, y, 572) > 0.88 else 0.0)), r)


def wool_puffs(rim):
    """Cotton wool glued on a page: tufts that lie against one another, each round and lit from above; the rim of a cloud is in the shade of a sky."""
    r = tones('7fa9c4', 'a9cbdc', 'd0e6ee', 'eef8f9', n=9) if rim else tones('a9b7ca', 'cfd8e2', 'ecf0f2', 'fffefa', n=9)
    tufts = [(x * 4 + 2 + (_hash(x, y, 581 + rim) - 0.5) * 2.6, y * 4 + 2 + (_hash(x, y, 583 + rim) - 0.5) * 2.6, 2.9 + _hash(x, y, 585 + rim) * 2.0) for x in range(4) for y in range(4)]

    def v(x, y):
        best = 0.0
        for cx, cy, q in tufts:
            dx, dy = (x + 0.5 - cx + 8) % 16 - 8, (y + 0.5 - cy + 8) % 16 - 8
            d = math.hypot(dx, dy) / q
            if d < 1.0:
                best = max(best, 0.40 + 0.54 * math.sqrt(1.0 - d * d) - 0.20 * (dx + dy) / q)
        return max(best, 0.34) + (nz(x, y, 587 + rim, 1.6, 1.6) - 0.5) * 0.10
    return lay(field(v), r)


BLOCK['cloud_mid'] = (lambda: wool_puffs(0), ('cloud_mid',))
BLOCK['cloud_rim'] = (lambda: wool_puffs(1), ('cloud_rim',))


def leaf_of(which):
    """An open page: print, a drop cap, and a ribbon of ornament over it. A letter is a dot or two."""
    r = tones('cdb688', 'e2cfa2', 'f0e2bc', 'f9f0d6', n=9)
    img = lay(field(lambda x, y: 0.66 + (nz(x, y, 575 + which, 5, 5) - 0.5) * 0.24), r)
    ink = rgb('4a3a44')
    cap = [rgb('b83c3a'), rgb('4a6aac'), rgb('d89a30')][which - 1]
    for y in range(3, 15, 3):
        x = 1
        while x < 15:
            n = 1 + int(_hash(x, y, 576 + which) * 3)
            for k in range(n):
                if x + k < 15 and not (x + k < 6 and y < 8):
                    img.putpixel((x + k, y), ink)
                    if _hash(x + k, y, 577) > 0.72:
                        img.putpixel((x + k, y - 1), ink)
            x += n + 1
    for y in range(3, 7):
        for x in range(1, 5):
            if (x, y) not in ((3, 4), (3, 6)):
                img.putpixel((x, y), cap)
    return img


for _w in (1, 2, 3):
    BLOCK[f'open_page_{_w}'] = ((lambda w=_w: leaf_of(w)), (f'open_page_{_w}',))


def mark(c):
    """A silk ribbon that hangs down: watered, with a darker selvedge."""
    r = tones(*DYES[c], n=11)
    img = Image.new('RGBA', (N, N), CLEAR)
    for y in range(N):
        for x in range(4, 12):
            v = 0.30 if x in (4, 11) else 0.55 + 0.18 * math.sin((x * 0.9 + y * 0.8)) + (nz(x, y, 581, 1.5, 6) - 0.5) * 0.3
            img.putpixel((x, y), r[max(0, min(10, int(round(v * 10))))])
    return img


for _w, _c in ((1, 'red'), (2, 'blue'), (3, 'green')):
    BLOCK[f'bookmark_{_w}'] = ((lambda c=_c: mark(c)), (f'bookmark_{_w}',))


# ================================================================== things, dot by dot: a letter is an ink, from its darkest to its lightest
INKS = {'0': '1c1626', '1': '3a2c3c', 'a': '6b3f14', 'b': '9c6420', 'c': 'cf9630', 'd': 'f2c754', 'e': 'fff0a8',  # brass
        'f': '3c4250', 'g': '646c7c', 'h': '929cac', 'i': 'c2cbd6', 'j': 'eef3f8',  # steel and glass
        'k': '5e1420', 'l': '93242c', 'm': 'c8403c', 'n': 'e86c58', 'o': 'f8a890',  # red
        'p': '42291b', 'q': '65412a', 'r': '8d5f3a', 's': 'b98853', 't': 'dcb67e',  # wood
        'u': '8f8370', 'v': 'bdb09a', 'w': 'e0d6c2', 'x': 'f6efdf', 'y': 'ffffff',  # paper and cloth
        'A': '1e3a6e', 'B': '3560a4', 'C': '5a8ccc', 'D': '92bce6', 'E': 'd2e8f8',  # blue
        'F': '1f4a2c', 'G': '356e3a', 'H': '56984a', 'I': '88c264', 'J': 'bce494',  # green
        'K': '7c2e52', 'L': 'b2507c', 'M': 'e088a4', 'N': 'f8bcc8',  # rose
        'O': '4e2f7c', 'P': '7650ae', 'Q': 'a684d6', 'R': 'd8c2f4', 'S': 'a8481c', 'T': 'e07a2c', 'U': 'faa850'}


def art(text, w=16, h=16):
    rows = text.strip('\n').split('\n')
    assert len(rows) == h and all(len(r) == w for r in rows), (len(rows), [len(r) for r in rows], text[:40])
    img = Image.new('RGBA', (w, h), CLEAR)
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.':
                img.putpixel((x, y), rgb(INKS[c]))
    return img


@item('lost_pirates')
def lost_pirates():
    # his ring: gold, with a pearl
    return art("""
................
......aaaa......
....aacddcaa....
...acdeeddcca...
..acde....dcca..
..acd......cca..
.acd........cca.
.acd........cca.
.acc........cba.
.abc........cba.
..abc......cba..
..abbc....cbba..
...abbaaaabba...
....aauvwvaa....
......vxyv......
.......uv.......""")


@item('lost_space')
def lost_space():
    # the lamp off its head: glass, and a wire like a word in it
    return art("""
................
......kllk......
.....lmnnml.....
....lmoyonml....
....mnyonnnl....
....mnodmdnl....
....mnndmdnl....
....lnmdndml....
.....lmdddl.....
......lmml......
......fghf......
......ghih......
......fghf......
......ghih......
.......gg.......
.......ff.......""")


@item('lost_castle')
def lost_castle():
    # a plume for a helmet
    return art("""
..........mm....
........mnnom...
......mmnoonm...
.....mnnoonnl...
....mnooonnml...
....mnoonnmll...
...mnoonnmll....
...mnonnmmlk....
...lnnnmmll.....
...lmnnmlk......
....lmmllk......
....lmlkc.......
.....lkcd.......
......bcc.......
......bc........
.....bb.........""")


@item('lost_dinos')
def lost_dinos():
    # the third horn
    return art("""
................
............uw..
...........uwy..
..........uwxw..
.........uwxwv..
........uwxwv...
.......uwxxwv...
......uwxxwv....
.....uwxxwvu....
....uwxxwwv.....
...uvxxwwvu.....
...uvwwwvu......
..GHIvvvu.......
..GHHIIH........
..FGGHHG........
...FFGF.........""")


@item('lost_dacha')
def lost_dacha():
    # a mouse of felt, with a tail of wool
    return art("""
................
................
................
.........gg.gg..
........gMNgMNg.
........gNMhNMg.
.....ghhhhhhhh..
...ghhiiihhhhhg.
..ghiiiihhh0hhh.
..ghiihhhhhhhhM.
..fghhhhhhhhhg..
...fgghhhhggg...
.M...ff...ff....
M.M......M......
.M.MMM.MM.......
......M.........""")


@item('pillow')
def pillow():
    return art("""
................
.v............v.
vxwvvvvvvvvvvwxv
.wxxxDxxxDxxxxw.
.vxyxDyyxDxxxxv.
.vxyyDyxxDxxxwv.
.vxyxDxxxDxxxwv.
.vxxxDxxxDxxwwv.
.vxxxDxxxDxxwvv.
.vxxxCxxxCwwwvv.
.vwxxCxwwCwwvvv.
.vwwwCwwwCvvvvu.
.uwwwCwvvCvvvuu.
vwvvvuuuuuuuvvwv
.u............u.
................""")


@item('book_wax')
def book_wax():
    # a stick of wax that has not made up its mind which colour it is
    return art("""
............mn..
...........mnno.
..........lmnn..
.........xlmm...
........wxxl....
.......wxxwd....
......cwxwdd....
.....bcdwdd.....
....Gbcddd......
...FGHbcd.......
..AFGHHb........
..ABFGH.........
.OABBFG.........
.OPABB..........
.0OPA...........
..0O............""")


@item('page')
def page():
    # a leaf that came loose: the wolf is on it, and he looks at one
    return art("""
...uvvvvvvvvvu..
...vxxxxxxxxwv..
..vxxy1xx1xxwv..
..vxy111111xwv..
..vxx1c11c1xwv..
..vxx111111xwv..
..vxxx1111xxwv..
..vxxxx11xxxwv..
..vxxxxxxxxxwv..
..vx1u1u11uxwv..
..vxu11u1u1xwu..
..vx11u1u11xwu..
..vxu1u11u1xvu..
..vwxxxxxxwwvuu.
...vwwwwwvvuv...
....uuuuuuu.....""")


@item('mark')
def mark_item():
    # a ribbon with a tassel, rolled at its end
    return art("""
................
....klmmmmlk....
...klmnonnmlk...
...lmnonnmmlk...
...lmnnnmmmlk...
...lmnonmmllk...
...lmnnnmmllk...
...lmnonmmllk...
...lmnnmmmllk...
...lmnonmmllk...
...lmnnmmmllk...
...lmmmmlmllk...
...lmmlkklmlk...
...lmlk..klmk...
...lkc....clk...
....cd....dc....""")


@item('ship_bottle')
def ship_bottle():
    return art("""
................
................
................
....ghhhhhhhg...
..ghiEEEEEEEihg.
.ghiEEEmEEEEEEih
.giEyEEmxxEEEEEh
rsEyEExrxxxEEEEi
rtEEEExrxxxxEEEi
qsEEEEwrwwwwEEEh
.giEsrrrrrrrsEEh
.ghDCrqqqqqrCDih
..ghDDCCCCCCDhg.
....ghhhhhhhg...
..pqrrrrrrrrrqp.
..p..........p..""")


@item('jam')
def jam():
    return art("""
......mmmm......
....mmxmxmmm....
...mxmmxmxmxm...
...lmxmmxmmxl...
....tsrtsrts....
...hljjmnnmlh...
..hlmjnommmmlh..
..glmjmmnommlh..
..glxxxxxxxxmg..
..glxxmmGxxxmg..
..glxmnmmxxxmg..
..glxxmlmxxxlg..
..glxxxxxxxxlg..
..gkllmmmmllkg..
...gkkllllkkg...
....fggggggf....""")


@item('plough')
def plough():
    # one who ploughs, of tin
    return art("""
................
.........GG..x..
........GHIGxw..
...cd..GHIIHw.x.
..c.d..GIJIIHxw.
...cdHHHGIIIIw..
.HHHIIIIHGI0Iw..
.GIJJIIIIHIIIId.
HGIIGIIGIIHIIcc.
.GHIGIIGIIIHg...
..GHHHHHHHHGhi..
..GHG.GHGGHG.hi.
..GHG.GHG.GHGghi
..wxw.wxw.wxwfgh
.pqppqppqqppqp..
..qp.qpq..qpq...""")


@item('glow_star')
def glow_star():
    return art("""
.......IJ.......
.......IJ.......
......IJyJ......
......IyyJ......
IIIIIIJyyJJJJJJ.
.IJyyyyyyyyyyJ..
..IJyyyyyyyyJ...
...IJyyyyyyJ....
....IyyyyyyI....
....IyyyyyyJ....
...IJyyJJyyJI...
...IyyJ..JyyI...
..IJyJ....JyJI..
..IJI......IJI..
..II........II..
................""")


# the jam, eaten: what is left in the jar
@item('jam_1')
def jam_1():
    return eaten(jam(), 5)


@item('jam_2')
def jam_2():
    return eaten(jam(), 8)


def eaten(img, down):
    """The lid is off, and the jam stands lower by so many dots; the label stays, and what is on it."""
    glass, dim, edge = rgb('d6e0e8'), rgb('b4c0cc'), rgb('929cac')
    out = Image.new('RGBA', (16, 16), CLEAR)
    for y in range(5, 16):
        for x in range(16):
            c = img.getpixel((x, y))
            label, rim = 4 <= x <= 11 and 8 <= y <= 12, x in (2, 13) or y >= 14 or (y == 5 and x in (3, 12)) or (y == 13 and x in (3, 12))
            if not c[3]:
                continue
            if label or rim or y > 5 + down:
                out.putpixel((x, y), c)
            elif y == 5 + down:
                out.putpixel((x, y), rgb(INKS['n']))
            else:
                out.putpixel((x, y), rgb('f4f8fa') if x == 4 else dim if x > 10 else glass)
    # the mouth of it, and a spoon that stands in what is left
    for x in range(4, 12):
        out.putpixel((x, 4), edge)
        out.putpixel((x, 5), glass if x < 9 else dim)
    for x, y, k in ((10, 6, 'h'), (11, 4, 'i'), (11, 5, 'h'), (12, 3, 'j'), (12, 2, 'i'), (13, 1, 'i'), (13, 0, 'h'), (10, 7, 'g')):
        out.putpixel((x, y), rgb(INKS[k]))
    return out


# the shield: cardboard, and a wall painted on it with what there was. One sheet for all of it: before (0 0), behind (16 0), the edge of the board (0 24)
@item('shield')
def shield():
    img = Image.new('RGBA', (32, 32), CLEAR)
    card = tones(*WOODS['pine'], n=11)
    brick, line = tones(*DYES['red'], n=9), rgb('e8ddc6')
    front = lay([[0.60 + (nz(x, y, 591, 1.3, 5) - 0.5) * 0.3 for x in range(16)] for y in range(24)], card)
    for y in range(1, 23):
        for x in range(1, 15):
            j = (y - 1) // 3
            k = (x + (j % 2) * 3) % 6
            if (y - 1) % 3 == 0 or k == 0:
                c = line
            else:
                c = brick[max(0, min(8, int(4.4 + (0.9 if (y - 1) % 3 == 1 else -0.9) + (_hash((x + (j % 2) * 3) // 6, j, 593) - 0.5) * 3)))]
            if _hash(x, y, 594) > 0.06:
                front.putpixel((x, y), blend(front.getpixel((x, y)), c, 0.9))
    # ivy down one side of it, and a small window, with somebody in it who laughs
    ivy = [rgb(DYES['green'][i]) for i in (1, 2, 3)]
    for i, (x, y) in enumerate(((2, 2), (3, 3), (2, 5), (1, 6), (3, 7), (2, 9), (3, 10), (1, 11), (2, 13), (3, 14), (2, 16), (3, 18), (4, 19))):
        front.putpixel((x, y), ivy[1])
        front.putpixel((x + 1, y), ivy[2 if i % 2 else 1])
        front.putpixel((x, min(23, y + 1)), ivy[0])
    for y in range(6, 14):
        for x in range(7, 14):
            e = x in (7, 13) or y in (6, 13)
            front.putpixel((x, y), rgb(DYES['brown'][1 if y == 13 or x == 13 else 2]) if e else rgb('bfe0f2'))
    for x, y in ((9, 8), (11, 8), (8, 10), (9, 11), (10, 11), (11, 11), (12, 10)):
        front.putpixel((x, y), rgb('2a2433'))
    back = lay([[0.42 + (0.10 if x % 4 == 0 else -0.06 if x % 4 == 2 else 0.0) + (nz(x, y, 596, 1.3, 5) - 0.5) * 0.24 for x in range(16)] for y in range(24)], card)
    for y in (4, 5, 6, 16, 17, 18):
        for x in range(16):
            back.putpixel((x, y), blend(back.getpixel((x, y)), rgb('f2dc9c'), 0.78 if y not in (6, 18) else 0.6))
    for i, row in enumerate(("k.k.kk.kk", "kkk.kk.k.", "..k.k.kkk")):
        for x, c in enumerate(row):
            if c == 'k':
                back.putpixel((4 + x, 9 + i), rgb('7a5228'))
    img.paste(front, (0, 0))
    img.paste(back, (16, 0))
    # the edge: the wave between two sheets of paper
    for y in range(24, 32):
        for x in range(32):
            img.putpixel((x, y), card[8 if y % 4 in (0, 3) else 3 if (x + (y % 4)) % 4 < 2 else 6])
    return img


# ================================================================== two blocks that are not of any room
for _i in range(3):
    def star_block(i=_i):
        """Stars to stick to a ceiling: one large and some small, not in a row."""
        img = Image.new('RGBA', (N, N), CLEAR)
        r = [rgb(c) for c in ('8cc47c', 'b4e09c', 'dcf6c0', 'f8ffe4')]
        spots = (((7, 8, 5), (13, 3, 2)), ((5, 5, 3), (11, 11, 4)), ((8, 7, 4), (3, 13, 2), (13, 13, 1)))[i]
        for cx, cy, big in spots:
            for y in range(N):
                for x in range(N):
                    a, b = x - cx, y - cy
                    q = math.hypot(a, b)
                    t = abs(((math.atan2(b, a) + math.pi / 2 + 0.2 * i) + math.pi / 5) % (2 * math.pi / 5) - math.pi / 5)
                    lim = big * (1.0 - t * 0.92)
                    if q <= lim + 0.3:
                        img.putpixel((x, y), r[3 if q < lim * 0.45 else 2 if q < lim * 0.8 else 1])
        return img
    BLOCK[f'glow_star_{_i}'] = (star_block, (f'glow_star_{_i}',))


@block('mark')
def mark_block():
    # it lies: a strip of silk across, and a pin through it
    img = Image.new('RGBA', (N, N), CLEAR)
    r = tones(*DYES['red'], n=11)
    for y in range(1, 15):
        for x in range(5, 11):
            if y > 11 and abs(x - 7.5) < (y - 11) * 0.9:
                continue
            v = 0.34 if x in (5, 10) else 0.58 + 0.16 * math.sin(x * 0.9 + y * 0.8)
            img.putpixel((x, y), r[max(0, min(10, int(v * 10)))])
    for x, y, c in ((7, 4, 'f2c754'), (8, 4, 'cf9630'), (7, 5, 'cf9630'), (8, 5, '9c6420'), (7, 3, 'fff0a8')):
        img.putpixel((x, y), rgb(c))
    return img


def main(argv):
    n = 0
    done = set()
    for table, folder in ((BLOCK, 'block'), (ITEM, 'item')):
        for name in table:
            if argv and not any(a in name for a in argv):
                continue
            f, group = table[name]
            if (folder, group) in done:
                continue
            done.add((folder, group))
            q = f()
            for k, img in zip(group, q if isinstance(q, list) else [q]):
                save(img, f'{folder}/bed_{k}.png')
                n += 1
    print(n, 'pictures of other rooms')


if __name__ == '__main__':
    main(sys.argv[1:])
