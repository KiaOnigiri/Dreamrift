"""The screens of the hotel: the reception desk, the drinks machine, the panels of the two lifts, the booklet, the guest book, the board where a number is made up;
and what closes over the eyes: the velvet, the dust sheet, the arms of the Paperer. Sizes are those of client/HotelGui.java and client/HotelEyes.java.
    python3 tools/hotel_gui.py"""
import math, os, sys
from PIL import Image
from hotel_kit import *
from hotel_kit import _hash
from px import save

MAH, WAL = WOOD['mahogany'], WOOD['walnut']
INK = tones('1c1210', '30201a', '4a3428', '6a4e3a', '8c6e54', n=11)

def rect(img, x, y, w, h, c):
    for j in range(h):
        for i in range(w):
            put(img, x + i, y + j, c)

def planks(img, x, y, w, h, r, base, seed, tall=18, along='x'):
    """Boards laid one under another, each with its own run of grain. Repeats every `tall` rows, so that rows can be left out or added."""
    for j in range(h):
        for i in range(w):
            a, b = (i, j) if along == 'x' else (j, i)
            b = b % tall
            n = _hash(b // 1, 7, seed) * 1.1 - 0.55
            k = _hash((a + int(_hash(b, 9, seed) * 60)) // (22 + int(_hash(b, 5, seed) * 20)), b, seed + 1)
            t = base + n * 0.9 + (0.8 if k > 0.78 else -0.7 if k < 0.22 else 0.0)
            put(img, x + i, y + j, tone(r, round(t * 2) / 2))

def frame(img, x, y, w, h, r, hi, lo, line=None, corner=True):
    """One raised edge: light above and to the left, dark below and to the right."""
    for i in range(w):
        put(img, x + i, y, tone(r, hi)); put(img, x + i, y + h - 1, tone(r, lo))
    for j in range(1, h - 1):
        put(img, x, y + j, tone(r, hi - 0.5)); put(img, x + w - 1, y + j, tone(r, lo + 0.5))
    if line is not None:
        for i in range(w):
            put(img, x + i, y - 1, line); put(img, x + i, y + h, line)
        for j in range(-1, h + 1):
            put(img, x - 1, y + j, line); put(img, x + w, y + j, line)

def round_off(img, x, y, w, h, c=CLEAR):
    for a, b in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        img.putpixel((x + a, y + b), c)

def slot(img, x, y, r=INK, dark=True):
    """A place for one stack, 18 by 18 with its edges; x, y are the corner of the stack in it."""
    for j in range(18):
        for i in range(18):
            edge_dark, edge_light = i == 0 or j == 0, i == 17 or j == 17
            if edge_dark and edge_light:
                t = 4.5
            elif edge_dark:
                t = 0.5 if dark else 3.0
            elif edge_light:
                t = 6.5 if dark else 9.6
            else:
                t = 1.6 + (i + j) * 0.03 if dark else 6.2 + (i + j) * 0.03
                if (i == 1 or j == 1):
                    t -= 0.6
            put(img, x - 1 + i, y - 1 + j, tone(r, round(t * 2) / 2))

def stud(img, x, y):
    put(img, x, y, tone(BRASS, 9)); put(img, x + 1, y, tone(BRASS, 7)); put(img, x, y + 1, tone(BRASS, 6)); put(img, x + 1, y + 1, tone(BRASS, 3))

def brass_line(img, x, y, n, across=True):
    for i in range(n):
        for k, t in enumerate((8.0, 5.5, 2.5)):
            u = 0.7 * math.sin(i * 0.21) if n > 30 else 0.0
            put(img, x + (i if across else k), y + (k if across else i), tone(BRASS, round((t + u) * 2) / 2))

def button(img, x, y, w, h, state, r=None):
    """A key of the desk: brass rim, a face of enamel or wood. state 0 at rest, 1 under the hand, 2 not to be had."""
    r = r or DYE['red']
    base = {0: 4.6, 1: 6.4, 2: 3.4}[state]
    f = r if state != 2 else WAL
    for j in range(h):
        for i in range(w):
            rim = i == 0 or j == 0 or i == w - 1 or j == h - 1
            if rim:
                t = 8.0 if j == 0 else 7.0 if i == 0 else 3.5 if j == h - 1 else 4.5
                if state == 1:
                    t += 1.5
                if state == 2:
                    t -= 2.0
                c = tone(BRASS, t)
            else:
                t = base + (0.9 if j == 1 else -0.9 if j == h - 2 else 0.0) + (0.3 - j / h) * 1.6
                c = tone(f, round(t * 2) / 2)
            put(img, x + i, y + j, c)
    round_off(img, x, y, w, h)

BELL_16 = '''
.......bb.......
......bBBb......
.......bb.......
.....bbbbbb.....
...bbBBBBBBbb...
..bBWWBBBBBBBb..
.bBWWBBBBBBBBBb.
.bBWBBBBBBBBBdb.
bBWBBBBBBBBBBddb
bBBBBBBBBBBBdddb
bbbbbbbbbbbbbbbb
.kkkkkkkkkkkkkk.
kKKKKKKKKKKKKKKk
.kkkkkkkkkkkkkk.
'''
def bell16(img, x, y):
    return rows(img, x, y, BELL_16, {'b': (BRASS, 2.5), 'B': (BRASS, 7), 'W': (BRASS, 10), 'd': (BRASS, 4.5), 'k': (IRON, 1.5), 'K': (IRON, 4)})

# ================================================================================================ the desk
LEFT, MID, RIGHT = 82, 176, 58
W = LEFT + MID + RIGHT
def desk():
    """Three strips that are put together to any height: the head (18), one row of the cloakroom (18), and the foot with the guest's own pockets (97)."""
    img = new(512, 256)
    # ---- wood under everything
    planks(img, 0, 0, LEFT, 133, WAL, 3.4, 11); planks(img, LEFT + MID, 0, RIGHT, 133, WAL, 3.4, 12)
    planks(img, LEFT, 0, MID, 36, MAH, 4.4, 13)
    # the paper the guest's own things lie on
    for j in range(36, 133):
        for i in range(MID):
            n = nz(i, j, 5, 23, 17, 176, 97) * 0.9 - 0.45
            put(img, LEFT + i, j, tone(PAPER, round((8.0 + n - (j - 36) * 0.008) * 2) / 2))
    for x0, w in ((0, LEFT), (LEFT + MID, RIGHT)):                             # edges of the side boards
        for j in range(133):
            put(img, x0, j, tone(WAL, 6.0)); put(img, x0 + w - 1, j, tone(WAL, 1.5))
            put(img, x0 + 1, j, tone(WAL, 4.5)); put(img, x0 + w - 2, j, tone(WAL, 2.5))
        for i in range(w):
            put(img, x0 + i, 0, tone(WAL, 7.0)); put(img, x0 + i, 1, tone(WAL, 5.0)); put(img, x0 + i, 132, tone(WAL, 1.0)); put(img, x0 + i, 131, tone(WAL, 2.0))
        stud(img, x0 + 4, 4); stud(img, x0 + w - 6, 4); stud(img, x0 + 4, 127); stud(img, x0 + w - 6, 127)
    # ---- the main board: its rim, a brass line round the paper
    for j in range(133):
        put(img, LEFT, j, tone(MAH, 7.0)); put(img, LEFT + 1, j, tone(MAH, 5.5)); put(img, LEFT + MID - 1, j, tone(MAH, 1.5)); put(img, LEFT + MID - 2, j, tone(MAH, 3.0))
    for i in range(MID):
        put(img, LEFT + i, 0, tone(MAH, 8.0)); put(img, LEFT + i, 1, tone(MAH, 6.0)); put(img, LEFT + i, 132, tone(MAH, 1.0)); put(img, LEFT + i, 131, tone(MAH, 2.5))
    brass_line(img, LEFT + 2, 36, MID - 4)
    for j in range(39, 129):
        put(img, LEFT + 2, j, tone(BRASS, 7)); put(img, LEFT + 3, j, tone(BRASS, 4)); put(img, LEFT + MID - 3, j, tone(BRASS, 4)); put(img, LEFT + MID - 4, j, tone(BRASS, 7))
    brass_line(img, LEFT + 2, 128, MID - 4)
    # ---- the places
    for i in range(9):
        slot(img, LEFT + 8 + i * 18, 18)                                       # a row of pigeon-holes
    for k in range(3):
        for i in range(9):
            slot(img, LEFT + 8 + i * 18, 36 + 13 + k * 18, PAPER, False)
    for i in range(9):
        slot(img, LEFT + 8 + i * 18, 36 + 13 + 58, PAPER, False)
    # ---- what is laid over it by the screen
    for s in range(3):
        button(img, 320, s * 20, 35, 20, s, MAH)
        button(img, 360, s * 24, 50, 24, s)
        button(img, 414, s * 20, 17, 20, s, MAH)
    slot(img, 437, 1)                                                          # a place for a parcel to the bed
    slot(img, 437, 21)                                                         # and one that is still boarded up
    planks(img, 436, 20, 18, 18, WAL, 4.0, 15, 6)
    frame(img, 436, 20, 18, 18, WAL, 6.5, 1.5)
    for k in range(3, 15):
        for d in (0, 1):
            put(img, 436 + k + d if k + d < 17 else 436 + k, 20 + k, tone(WAL, 6.5 if d == 0 else 2.0)); put(img, 436 + 17 - k, 20 + k, tone(WAL, 6.0))
    stud(img, 439, 23); stud(img, 449, 33)
    bell16(img, 460, 0)
    # a little suitcase and a receiver, for the narrow keys
    rows(img, 460, 18, '''
...dddddd...
..d......d..
.bbbbbbbbbb.
bBBBBBBBBBBb
bBgBBBBBBgBb
bbbbbbbbbbbb
bBBBBggBBBBb
bBBBBBBBBBBb
.bbbbbbbbbb.
''', {'b': (LEATHER, 2), 'B': (LEATHER, 6), 'g': (BRASS, 8), 'd': (LEATHER, 3)})
    rows(img, 476, 18, '''
.kkkkkkkkkk.
kKKKKKKKKKKk
kKKkkkkkkKKk
kKKk....kKKk
.kk..gg..kk.
...kkggkk...
..kKKggKKk..
.kKKKKKKKKk.
.kkkkkkkkkk.
''', {'k': (IRON, 1.5), 'K': (IRON, 5), 'g': (BRASS, 8)})
    return img

# ================================================================================================ the machine
def machine():
    img = new(256, 256)
    r = DYE['red']
    for j in range(132):
        for i in range(176):
            t = 5.6 - (i + j * 0.8) * 0.011 + nz(i, j, 3, 40, 30, 176, 132) * 0.5
            put(img, i, j, tone(r, round(t * 2) / 2))
    frame(img, 1, 1, 174, 130, r, 8.0, 2.0); frame(img, 0, 0, 176, 132, BRASS, 8.0, 3.0); frame(img, 2, 2, 172, 128, r, 6.5, 3.0)
    round_off(img, 0, 0, 176, 132)
    for x, y in ((5, 5), (169, 5), (5, 125), (169, 125)):
        stud(img, x, y)
    # three lit windows, a cup behind each
    for k in range(3):
        x0 = 13 + k * 52
        for j in range(46):
            for i in range(46):
                d = math.hypot((i - 22.5) / 23.0, (j - 20) / 26.0)
                put(img, x0 + i, 22 + j, tone(WARM, round((8.6 - d * 3.0) * 2) / 2))
        frame(img, x0 - 1, 21, 48, 48, BRASS, 3.0, 8.5); frame(img, x0 - 2, 20, 50, 50, BRASS, 8.0, 3.5)
        for i in range(3, 43):                                                 # the shelf it stands on
            put(img, x0 + i, 61, tone(BRASS, 8)); put(img, x0 + i, 62, tone(BRASS, 4)); put(img, x0 + i, 63, tone(WARM, 4))
        for i in range(8):                                                     # the glass
            put(img, x0 + 4 + i, 12 + 22 - i, blend(img.getpixel((x0 + 4 + i, 12 + 22 - i)), (255, 255, 255, 255), 0.5))
            put(img, x0 + 5 + i, 12 + 22 - i, blend(img.getpixel((x0 + 5 + i, 12 + 22 - i)), (255, 255, 255, 255), 0.35))
    for s in range(3):
        button(img, 176, s * 20, 48, 20, s, DYE['green'])
    return img

# ================================================================================================ the lift, and the lift that goes elsewhere
def plate_field(img, x, y, w, h, base=6.0):
    """Brushed brass."""
    for j in range(h):
        for i in range(w):
            t = base + (0.5 - i / w) * 1.6 + (_hash((i + int(_hash(j, 1, 3) * 90)) // 17, j, 4) - 0.5) * 1.1
            put(img, x + i, y + j, tone(BRASS, round(t * 2) / 2))

def round_key(img, x, y, d, state):
    """A round button of the lift: 0 at rest, 1 under the finger, 2 lit."""
    c = (d - 1) / 2.0
    for j in range(d):
        for i in range(d):
            q = math.hypot(i - c, j - c)
            if q > d / 2.0:
                continue
            if q > d / 2.0 - 1.6:
                t = 2.0 if state != 1 else 3.0
                put(img, x + i, y + j, tone(IRON, t))
            elif q > d / 2.0 - 2.6:
                put(img, x + i, y + j, tone(BRASS, 8.5 if i + j < d - 2 else 4.0))
            else:
                if state == 2:
                    put(img, x + i, y + j, tone(WARM, round((9.4 - q * 0.45) * 2) / 2))
                else:
                    t = 9.0 - (i + j) * 0.10 + (0.8 if state == 1 else 0.0)
                    put(img, x + i, y + j, tone(LINEN if state == 0 else PAPER, round(t * 2) / 2))

def lift():
    """Head (30), a floor (24), foot (38); 132 wide. The keys at 140."""
    img = new(256, 256)
    plate_field(img, 0, 0, 132, 92)
    frame(img, 0, 0, 132, 92, BRASS, 9.0, 2.0); frame(img, 1, 1, 130, 90, BRASS, 8.0, 3.0)
    for j in range(4, 88):
        put(img, 4, j, tone(BRASS, 3.0)); put(img, 5, j, tone(BRASS, 8.0)); put(img, 126, j, tone(BRASS, 3.0)); put(img, 127, j, tone(BRASS, 8.0))
    for i in range(4, 128):
        put(img, i, 4, tone(BRASS, 3.0)); put(img, i, 5, tone(BRASS, 8.0)); put(img, i, 86, tone(BRASS, 3.0)); put(img, i, 87, tone(BRASS, 8.0))
    for x, y in ((8, 8), (122, 8), (8, 82), (122, 82)):
        stud(img, x, y)
    round_off(img, 0, 0, 132, 92)
    for s in range(3):
        round_key(img, 140, s * 20, 18, s)
    return img

def buttons():
    """The panel in the lift that does not go where one has to: thirteen keys in two rows, 104 by 204; the keys at 112."""
    img = new(256, 256)
    plate_field(img, 0, 0, 104, 204, 5.6)
    frame(img, 0, 0, 104, 204, BRASS, 9.0, 2.0); frame(img, 1, 1, 102, 202, BRASS, 8.0, 3.0)
    for x, y in ((5, 5), (97, 5), (5, 197), (97, 197)):
        stud(img, x, y)
    round_off(img, 0, 0, 104, 204)
    for i in range(12, 92):                                                    # the slot of the little lamp that shows the floor
        for j in range(10, 28):
            put(img, i, j, tone(IRON, 1.0 if 11 < j else 0.5))
    frame(img, 12, 10, 80, 18, BRASS, 3.0, 9.0)
    # where a key would be between the twelfth and the fourteenth the brass is worn a little brighter
    for j in range(26):
        for i in range(30):
            d = math.hypot((i - 14.5) / 14.0, (j - 12.5) / 11.0)
            if d < 1.0:
                x, y = 14 + i, 170 + j
                put(img, x, y, blend(img.getpixel((x, y)), tone(BRASS, 9.0), 0.42 * (1.0 - d)))
    for s in range(3):
        round_key(img, 112, s * 24, 22, s)
    return img

# ================================================================================================ paper
def page(img, x, y, w, h, side, seed):
    """One page of an open book: side -1 is the left one, 1 the right. It goes down towards the spine."""
    for j in range(h):
        for i in range(w):
            u = (w - 1 - i) if side < 0 else i                                 # from the spine
            t = 9.4 - 3.6 * math.exp(-u / 7.0) + (nz(i, j, seed, 31, 27, w, h) - 0.5) * 0.9 - (0.7 if j > h - 4 else 0.0) - (0.6 if u > w - 3 else 0.0)
            put(img, x + i, y + j, tone(PAPER, round(t * 2) / 2))

def opened(cover, seed):
    """An open book, 292 by 180, its covers a little larger than its pages."""
    img = new(512, 256)
    for j in range(180):
        for i in range(292):
            e = min(i, 291 - i, j, 179 - j)
            t = 5.0 + (1.6 if j == 0 or i == 0 else -1.8 if j == 179 or i == 291 else 0.0) + (_hash((i + j // 2) // 2, j, seed) - 0.5) * 0.9
            put(img, i, j, tone(cover, round(t * 2) / 2))
    round_off(img, 0, 0, 292, 180)
    for i in range(140, 152):
        for j in range(1, 179):
            put(img, i, j, tone(cover, 3.0))
    page(img, 6, 5, 140, 169, -1, seed); page(img, 146, 5, 140, 169, 1, seed + 1)
    for k, t in ((0, 5.0), (1, 6.5)):                                          # the leaves under the upper one
        for j in range(6, 175):
            put(img, 5 - k, j, tone(PAPER, t)); put(img, 286 + k, j, tone(PAPER, t))
        for i in range(8, 285):
            put(img, i, 174 + k, tone(PAPER, t - 0.5))
    for x, y in ((1, 1), (289, 1), (1, 177), (289, 177)):
        stud(img, x, y)
    return img

def rules():
    img = opened(DYE['red'], 41)
    for x0 in (12, 152):                                                       # a frame of two lines on either page
        for i in range(128):
            for y, t in ((11, 6.5), (13, 5.0), (166, 5.0), (168, 6.5)):
                put(img, x0 + i, y, blend(img.getpixel((x0 + i, y)), tone(DYE['red'], t), 0.75))
        for j in range(11, 169):
            for x, t in ((x0, 6.5), (x0 + 2, 5.0), (x0 + 125, 5.0), (x0 + 127, 6.5)):
                put(img, x, j, blend(img.getpixel((x, j)), tone(DYE['red'], t), 0.75))
        for x, y in ((x0 - 1, 10), (x0 + 125, 10), (x0 - 1, 165), (x0 + 125, 165)):          # squares at its corners
            rect(img, x, y, 5, 5, tone(DYE['red'], 5)); rect(img, x + 1, y + 1, 3, 3, tone(PAPER, 9)); put(img, x + 2, y + 2, tone(DYE['red'], 5))
    arrows(img, DYE['red'])
    bell16(img, 330, 40)
    return img

def arrows(img, r):
    """Leaves to turn: back and on, at rest and under the hand."""
    for s in range(2):
        for d in range(2):
            art_ = '''
.....x......
....xx......
...xxx......
..xxxxxxxxx.
.xxxxxxxxxx.
..xxxxxxxxx.
...xxx......
....xx......
.....x......
'''.strip('\n').split('\n')
            for j, row in enumerate(art_):
                for i, ch in enumerate(row if d == 0 else row[::-1]):
                    if ch == 'x':
                        put(img, 300 + d * 14 + i, s * 11 + j, tone(r, (7 if s else 4) + (1 if j < 4 else -1 if j > 5 else 0)))

def ledger():
    img = opened(DYE['green'], 57)
    for x0 in (12, 152):
        for k in range(8):                                                     # the lines guests write on
            y = 40 + k * 17
            for i in range(128):
                put(img, x0 + i, y, blend(img.getpixel((x0 + i, y)), tone(DYE['light_blue'], 6), 0.55))
        for i in range(128):
            for y in (20, 22):
                put(img, x0 + i, y, blend(img.getpixel((x0 + i, y)), tone(DYE['red'], 6), 0.7))
        for j in range(24, 164):
            put(img, x0 + 98, j, blend(img.getpixel((x0 + 98, j)), tone(DYE['red'], 7), 0.45))
    arrows(img, DYE['green'])
    # a ribbon to keep the place
    for j in range(150, 180):
        for i in range(5):
            put(img, 143 + i, j, tone(DYE['red'], 7 - i * 0.8 - (1.5 if j > 176 else 0)))
    for i in (1, 2, 3):
        put(img, 143 + i, 179, CLEAR)
    return img

def number():
    """The board on which a number is made up: 176 by 104, a plate of brass 104 by 36 screwed on it."""
    img = new(256, 128)
    planks(img, 0, 0, 176, 104, MAH, 4.6, 71, 26)
    frame(img, 0, 0, 176, 104, MAH, 8.0, 1.0); frame(img, 1, 1, 174, 102, MAH, 6.5, 2.0)
    round_off(img, 0, 0, 176, 104)
    for x, y in ((5, 5), (169, 5), (5, 97), (169, 97)):
        stud(img, x, y)
    for j in range(38):
        for i in range(108):
            x, y = 34 + i, 26 + j
            if i in (0, 107) and j in (0, 37):
                continue
            t = 6.6 - (i + j) * 0.018 + (_hash(i // 9, j, 6) - 0.5) * 0.7
            if j == 0 or i == 0:
                t = 9.0
            elif j == 37 or i == 107:
                t = 2.5
            elif j == 2 and 2 <= i <= 105 or i == 2 and 2 <= j <= 35:
                t = 3.0
            elif j == 35 and 2 <= i <= 105 or i == 105 and 2 <= j <= 35:
                t = 9.0
            put(img, x, y, tone(BRASS, round(t * 2) / 2))
    for i in range(108):
        img.putpixel((34 + i, 64), blend(img.getpixel((34 + i, 64)), (20, 8, 6, 255), 0.45))
    for x, y in ((38, 30), (135, 30), (38, 57), (135, 57)):
        stud(img, x, y)
    return img

# ================================================================================================ digits of brass
DIGIT = {
    '0': '.xxx.\nxx.xx\nxx.xx\nxx.xx\nxx.xx\nxx.xx\nxx.xx\n.xxx.', '1': '..xx.\n.xxx.\nxxxx.\n..xx.\n..xx.\n..xx.\n..xx.\nxxxxx', '2': '.xxx.\nxx.xx\n...xx\n..xx.\n.xx..\nxx...\nxx..x\nxxxxx',
    '3': '.xxx.\nxx.xx\n...xx\n..xx.\n...xx\n...xx\nxx.xx\n.xxx.', '4': '...xx\n..xxx\n.xxxx\nxx.xx\nxxxxx\n...xx\n...xx\n..xxx', '5': 'xxxxx\nxx...\nxxxx.\n...xx\n...xx\n...xx\nxx.xx\n.xxx.',
    '6': '..xx.\n.xx..\nxx...\nxxxx.\nxx.xx\nxx.xx\nxx.xx\n.xxx.', '7': 'xxxxx\nx..xx\n...xx\n..xx.\n..xx.\n.xx..\n.xx..\n.xx..', '8': '.xxx.\nxx.xx\nxx.xx\n.xxx.\nxx.xx\nxx.xx\nxx.xx\n.xxx.',
    '9': '.xxx.\nxx.xx\nxx.xx\n.xxxx\n...xx\n...xx\n..xx.\n.xx..'}
def digits():
    """Each digit 5 by 8 in a cell of 8 by 10. First row: cast and screwed on, for doors. Second: struck into brass. Third: white, to be coloured."""
    img = new(128, 32)
    for d, art_ in DIGIT.items():
        g = art_.split('\n'); x0 = int(d) * 8 + 1
        on = lambda i, j: 0 <= j < 8 and 0 <= i < 5 and g[j][i] == 'x'
        for j in range(8):
            for i in range(5):
                if on(i, j):
                    t = 8.6 - j * 0.35 + (0.9 if not on(i, j - 1) or not on(i - 1, j) else 0.0) - (1.6 if not on(i, j + 1) else 0.6 if not on(i + 1, j) else 0.0)
                    put(img, x0 + i, j, tone(BRASS, round(t * 2) / 2))
                    put(img, x0 + i, 10 + j, tone(BRASS, 1.0 if not on(i, j - 1) else 2.0))
                    put(img, x0 + i, 20 + j, (255, 255, 255, 255))
        for j in range(8):                                                     # the light catches the lower lip of what is struck in
            for i in range(5):
                if not on(i, j) and on(i, j - 1) and j < 9:
                    put(img, x0 + i, 10 + j, tone(BRASS, 10))
            if on(j % 5, 7):
                pass
        for i in range(5):
            if on(i, 7):
                put(img, x0 + i, 18, tone(BRASS, 10))
    return img

# ================================================================================================ what closes over the eyes
def velvet_folds(r, w, h, seed, hem=None, base=4.6):
    """Heavy cloth hanging in folds; repeats across."""
    img = new(w, h)
    n = 9
    pts = [(k + _hash(k, 1, seed) * 0.5) * w / n for k in range(n)]
    deep = [0.7 + 0.6 * _hash(k, 2, seed) for k in range(n)]
    for j in range(h):
        v = j / h
        for i in range(w):
            x = (i + math.sin(v * 3.0 + 0.6) * 2.2) % w
            t = 0.0
            for k in range(n):
                a, b = pts[k], pts[(k + 1) % n] + (w if k == n - 1 else 0)
                for s_ in (0, w, -w):
                    if a <= x + s_ < b:
                        u = (x + s_ - a) / (b - a)
                        t = (math.sin(u * math.pi) ** 0.8 * 2.0 - 1.0) * 2.3 * deep[k] + (0.5 - u) * 1.5
            t += base - v * 1.0 + (_hash(i, j // 3, seed + 3) - 0.5) * 0.35
            put(img, i, j, tone(r, round(max(0.0, min(10.0, t)) * 2) / 2))
    if hem:
        for i in range(w):
            for j in range(h - 14, h):
                k = j - (h - 14)
                lit = tone(BRASS, 8.0 if k == 0 else 5.5 if k == 1 else 3.0 if k == 2 else (7.5 - k * 0.3 if i % 3 == 0 else 4.5 if i % 3 == 1 else 2.0))
                if k > 2 and (i % 3 == 2 and k > 11 or k > 12 + (i % 2)):
                    lit = CLEAR
                put(img, i, j, lit)
    return img

def held():
    """An arm that reaches round from behind, cut out of wallpaper: 128 by 64, the hand to the left. White paper with its pattern pressed in, so that it takes the colour of any wall."""
    img = new(128, 64)
    r = tones('4c4850', '6c6870', '8e8a92', 'b0acb2', 'cecace', 'e8e5e6', 'fbfaf9', n=11)
    from hotel_tex import DAMASK
    d = [l for l in DAMASK.strip('\n').split('\n')]
    def solid(x, y):
        x -= 12
        arm = abs(y - (31 + (x - 40) * 0.10)) < 11.5 + (x - 40) * 0.055 and x > 34
        palm = ((x - 34) / 15.0) ** 2 + ((y - 31) / 13.5) ** 2 < 1.0
        fingers = False
        for k, (y0, ln, sl) in enumerate(((19, 30, -0.16), (26, 33, -0.05), (33.5, 32, 0.05), (41, 27, 0.18))):
            for q in range(ln):
                fx, fy = 30 - q, y0 + (30 - (30 - q)) * sl
                wide = 3.4 - q * 0.05
                if abs(x - fx) < 0.6 and abs(y - fy) < wide or (x - (30 - ln)) ** 2 + (y - (y0 + ln * sl)) ** 2 < 5.0:
                    fingers = True
        thumb = False
        for q in range(17):
            if (x - (36 - q * 0.55)) ** 2 + (y - (43 + q * 0.75)) ** 2 < 13.5 - q * 0.35:
                thumb = True
        return arm or palm or fingers or thumb
    grid = [[solid(x, y) for x in range(128)] for y in range(64)]
    at_ = lambda x, y: 0 <= x < 128 and 0 <= y < 64 and grid[y][x]
    for y in range(64):
        for x in range(128):
            if not grid[y][x]:
                continue
            up, dn = at_(x, y - 1) and at_(x, y - 2), at_(x, y + 1) and at_(x, y + 2)
            t = 7.4 - (y - 16) * 0.055
            row = d[y % len(d)]
            if row[x % len(row)] not in '. ':
                t -= 1.4
            if not up:
                t += 1.8
            if not dn or not at_(x + 1, y):
                t -= 2.6
            put(img, x, y, tone(r, round(max(0, min(10, t)) * 2) / 2))
    for y in range(64):                                                        # a torn edge all round it
        for x in range(128):
            if not grid[y][x] and any(at_(x + a, y + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                put(img, x, y, (40, 26, 30, 170))
    return img

def lining():
    """The inside of a suitcase, 128 by 128. On the left two tiles of its lining, quilted silk, the upper one for the lid and the lower for the other half; on the right the edge of either half in
    leather, the plate of the lock and the tongue that goes into it, and the leaves of a hinge."""
    img = new(128, 128)
    for part in range(2):
        for y in range(64):
            for x in range(64):
                # lozenges of sixteen, each a little cushion; a button where the seams cross
                a, b = (x + y) % 16, (x - y) % 16
                u, v = min(a, 16 - a), min(b, 16 - b)
                k = min(u, v)
                t = 3.2 + 2.9 * (1 - math.exp(-k / 2.6)) + (1.1 if (a < 8) == (b >= 8) else -0.5) * (0.4 + k / 12) + (nz(x, y, 851 + part, 9, 9, 64, 64) - 0.5) * 0.8 - (0.5 if part else 0.0)
                c = tone(DYE['purple'], max(0.0, round(t * 2) / 2))
                if u + v <= 1:
                    c = tone(BRASS, 8.5 if u + v == 0 else 5.0)
                elif k == 0:
                    c = tone(DYE['purple'], 1.5)
                put(img, x, y + part * 64, c)
        for y in range(14):                                                    # the edge: leather with two seams, and a lip of brass where the halves meet
            for x in range(64):
                j = y if part == 0 else 13 - y
                if j >= 11:
                    c = tone(BRASS, (8.5, 6.0, 3.0)[j - 11] + 0.6 * math.sin(x * 0.29))
                else:
                    t = 4.4 + (nz(x, y, 855 + part, 6, 4, 64, 16) - 0.5) * 2.0 + (1.2 if j == 0 else 0.0) - (1.4 if j == 10 else 0.0)
                    c = tone(LEATHER, round(t * 2) / 2)
                    if j in (3, 8) and x % 4 < 3:
                        c = tone(PAPER, 7.5 if x % 4 == 0 else 6.0)
                put(img, 64 + x, y + part * 16, c)
    for part, y0 in ((0, 32), (1, 52)):
        for j in range(20):
            for i in range(36):
                e = min(i, 35 - i, j, 19 - j)
                if e < 2 and min(i, 35 - i) + min(j, 19 - j) < 2:
                    continue
                t = 9.0 if (i == 0 or j == 0) else 2.5 if (i == 35 or j == 19) else 6.6 - (i + j) * 0.03 + (_hash(i // 7, j, 857) - 0.5) * 0.7
                if e == 2:
                    t = 3.4 if i == 2 or j == 2 else 8.4
                put(img, 64 + i, y0 + j, tone(BRASS, round(t * 2) / 2))
        for x, y in ((4, 4), (30, 4), (4, 14), (30, 14)):
            stud(img, 64 + x, y0 + y)
        if part == 0:                                                          # a keyhole, seen from its wrong side
            for j, row in enumerate(('.xxx.', 'xxxxx', 'xxxxx', '.xxx.', '..x..', '.xxx.', '.xxx.')):
                for i, ch in enumerate(row):
                    if ch == 'x':
                        put(img, 79 + i, y0 + 7 + j, (18, 8, 14, 255))
        else:                                                                  # the bolt
            for j in range(9):
                for i in range(12):
                    put(img, 76 + i, y0 + 1 + j, tone(STEEL, 8.0 if j < 2 else 6.0 - j * 0.25 if 0 < i < 11 else 3.0))
        for j in range(16):
            for i in range(14):
                t = 8.4 if i == 0 or j == 0 else 3.0 if i == 13 or j == 15 else 6.2 - (i + j) * 0.06
                put(img, 102 + i, y0 + j, tone(BRASS, round(t * 2) / 2))
        for x, y in ((104, 3), (111, 3), (104, 11), (111, 11)):
            stud(img, x, y0 + y)
    return img

NOTE_SIGNS = ['''
.........xxxx.......
.......xxxx.........
......xxx...........
.....xxx.......x....
.....xxx............
....xxx...x.........
....xxx.............
....xxx.............
....xxxx........x...
.....xxx............
.....xxxx...........
......xxxxx....xx...
........xxxxxxxx....
..........xxxx......
''', '''
....................
.x................x.
.x................x.
.xx..............xx.
.xx.xxxx.........xx.
.xxxxxxxxxxxxxxxxxx.
.xxxxxxxxxxxxxxxxxx.
.xxxxxxxxxxxxxxxxxx.
.xxxxxxxxxxxxxxxxxx.
.xx..............xx.
.xx..............xx.
.x................x.
''', '''
.......x..x.........
......x..x..........
.......x..x.........
......x..x..........
....................
...xxxxxxxxxxx......
...xxxxxxxxxxxxxx...
...xxxxxxxxxxx..xx..
...xxxxxxxxxxx...x..
...xxxxxxxxxxx..xx..
....xxxxxxxxxxxxx...
.....xxxxxxxxx......
....................
.xxxxxxxxxxxxxxx....
''', '''
.........xx.........
........x..x........
.......x....x.......
......xx.xx.xx......
......x..xx..x......
......x.xxxx.x......
......x.xxxx.x......
......x..xx..x......
......xxxxxxxx......
.......xxxxxx.......
........xxxx........
.........xx.........
.......xxxxxx.......
......xxxxxxxx......
''', '''
.......xxxxxx.......
......x......x......
.xxxxxxxxxxxxxxxxxx.
.xxxxxxxxxxxxxxxxxx.
.xx.xxxxxxxxxxxx.xx.
.xx.xxxxxxxxxxxx.xx.
.xx.xxxxx..xxxxx.xx.
.xx.xxxxx..xxxxx.xx.
.xx.xxxxxxxxxxxx.xx.
.xx.xxxxxxxxxxxx.xx.
.xxxxxxxxxxxxxxxxxx.
.xxxxxxxxxxxxxxxxxx.
''', '''
.........xx.........
.......xxxxxx.......
......xxxxxxxx......
.....xxxxxxxxxx.....
.....xxxxxxxxxx.....
.....xxxxxxxxxx.....
....xxxxxxxxxxxx....
....xxxxxxxxxxxx....
...xxxxxxxxxxxxxx...
..xxxxxxxxxxxxxxxx..
....................
.........xx.........
''', '''
.......xxxxxx.......
.....xxx....xxx.....
....xx...xx...xx....
...xx....xx....xx...
...x.....xx.....x...
..xx.....xx.....xx..
..xx.....xxxxx..xx..
..xx......xxxx..xx..
...x............x...
...xx..........xx...
....xx........xx....
.....xxx....xxx.....
.......xxxxxx.......
''', '''
.........xx.........
........xxxx........
......xxxxxxxx......
....xxxxxxxxxxxx....
..xxxxxxxxxxxxxxxx..
.xxxxxxxxxxxxxxxxxx.
....x..........x....
....x..xxx.xx..x....
....x..xxx.xx..x....
....x..xxx.....x....
....x..xxx.....x....
....xxxxxxxxxxxx....
''', '''
..xx............xx..
.xxxx..........xxxx.
.xxxxx........xxxxx.
.xxxxxxxxxxxxxxxxxx.
.xxxxxxxxxxxxxxxxxx.
.xxx..xxxxxxxx..xxx.
.xxx..xxxxxxxx..xxx.
.xxxxxxxx..xxxxxxxx.
..xxxxxxxxxxxxxxxx..
....xxxxxxxxxxxx....
......xxxxxxxx......
''', '''
.......x..x..x......
......x..x..x.......
.......x..x..x......
....................
...xxxxxxxxxxx......
...xxxxxxxxxxxxxx...
...xx.xxx.xxxx..xx..
...xxxxxxxxxxx...x..
...xxxxxxxxxxx..xx..
....xxxxxxxxxxxxx...
.....xxxxxxxxx......
....................
.xxxxxxxxxxxxxxx....
''', '''
...xxxx.............
..xx..xx............
.xx....xx...........
.xx....xxxxxxxxxxxx.
.xx....xxxxxxxxxxxx.
..xx..xx.....xx.xx..
...xxxx......xx.xx..
''', '''
.........x..........
........xx....x.....
.......xxx...xx.....
.......xxxx.xxx.....
......xxxxxxxxx.....
.....xxx.xxxxxxx....
.....xx..xxx..xx....
.....xx...x...xx....
......xx.....xx.....
.......xxxxxxx......
..xxxxxxxxxxxxxxxx..
....xxxxxxxxxxxx....
''']

def note():
    """A card of the house, 176 by 124, folded once across the middle; and beside it the twelve signs that stand over the words, 24 by 24 each."""
    img = new(256, 128)
    w, h = 176, 124
    for y in range(h):
        for x in range(w):
            if min(x, w - 1 - x) + min(y, h - 1 - y) < 2:
                continue
            t = 9.4 - (x + y) * 0.0035 + (nz(x, y, 861, 37, 29, w, h) - 0.5) * 0.9
            t += -0.9 if y == 62 else 0.7 if y == 63 else -0.35 * math.exp(-abs(y - 62) / 4.0) if y < 62 else 0.25 * math.exp(-abs(y - 63) / 4.0)
            e = min(x, w - 1 - x, y, h - 1 - y)
            if e == 0:
                t = 4.5
            elif e == 1:
                t = 9.8 if x == 1 or y == 1 else 7.0
            put(img, x, y, tone(PAPER, max(0.0, min(10.0, round(t * 2) / 2))))
    red = DYE['red']
    for i in range(6, w - 6):                                                  # a frame of two lines with squares at its corners
        for y, t in ((6, 5.0), (8, 6.5), (h - 9, 6.5), (h - 7, 5.0)):
            put(img, i, y, blend(img.getpixel((i, y)), tone(red, t), 0.75))
    for j in range(6, h - 6):
        for x, t in ((6, 5.0), (8, 6.5), (w - 9, 6.5), (w - 7, 5.0)):
            put(img, x, j, blend(img.getpixel((x, j)), tone(red, t), 0.75))
    for x, y in ((5, 5), (w - 10, 5), (5, h - 10), (w - 10, h - 10)):
        rect(img, x, y, 5, 5, tone(red, 5)); rect(img, x + 1, y + 1, 3, 3, tone(PAPER, 9)); put(img, x + 2, y + 2, tone(red, 5))
    for n, art_ in enumerate(NOTE_SIGNS):
        g = art_.strip('\n').split('\n')
        x0, y0 = 180 + n % 3 * 25 + 2, n // 3 * 25 + (24 - len(g)) // 2
        on = lambda i, j: 0 <= j < len(g) and 0 <= i < len(g[j]) and g[j][i] == 'x'
        for j in range(len(g)):
            for i in range(20):
                if on(i, j):                                                   # printed: a line round it, and within it paler
                    rim = not all(on(i + a, j + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                    put(img, x0 + i, y0 + j, tone(red, 4.0 if rim else 6.5))
    return img

# ================================================================================================ what flies and shines
def particles():
    """The print of a sole, twice, whole and worn; three bits of brass; the lights of those who go home. White where the game lays its own colour over it."""
    sole = '''
.....xxx.
....xxxxx
...xxxxxx
...xxxxxx
...xxxxxx
...xxxxxx
...xxxxx.
...xxxxx.
....xxx..
.........
....xxx..
....xxxx.
....xxxx.
.....xx..
'''.strip('\n').split('\n')
    for name, worn in (('hotel_step_0', False), ('hotel_past_step_0', True)):
        img = new(16, 16)
        on = lambda i, j: 0 <= j < len(sole) and 0 <= i < 9 and sole[j][i] == 'x'
        for j in range(16):
            for i in range(16):
                x, y = i - 3, j - 1
                if on(x, y):
                    rim = not all(on(x + a, y + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                    a = 255 if rim else 150 if (x + y) % 2 else 200
                    if worn and _hash(i, j, 871) < 0.34:
                        a = 40 if rim else 0
                    if a:
                        put(img, i, j, (255, 255, 255, a))
                elif not worn and any(on(x + a, y + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    put(img, i, j, (255, 255, 255, 46))                        # it glows a little beyond itself
        save(img, f'particle/{name}.png')
    for k, art_ in enumerate(('''
..x.x..
.xxxxx.
xxx.xxx
.x...x.
xxx.xxx
.xxxxx.
..x.x..
''', '''
.......
..xx...
.xxxx..
.xxxxx.
..xxx..
...x...
.......
''', '''
.......
.xxx...
.xxx...
..xx...
...xx..
....xx.
.......
''')):
        img = new(8, 8)
        for j, row in enumerate(art_.strip('\n').split('\n')):
            for i, ch in enumerate(row):
                if ch == 'x':
                    put(img, i, j, tone(BRASS, 9.5 - (i + j) * 0.55))
        save(img, f'particle/hotel_brass_{k}.png')
    for k, r in enumerate((3.4, 2.4)):
        img = new(8, 8)
        for j in range(8):
            for i in range(8):
                d = math.hypot(i - 3.5, j - 3.5)
                a = 1.0 if d < 1.0 else max(0.0, 1.0 - (d - 0.6) / r)
                if a > 0.04:
                    put(img, i, j, (255, 255, 255, int(255 * a ** 1.4)))
        save(img, f'particle/hotel_guest_{k}.png')

MADE = {'hotel_lining': lining, 'hotel_note': note, 'hotel_desk': desk, 'hotel_machine': machine, 'hotel_lift': lift, 'hotel_buttons': buttons, 'hotel_rules': rules, 'hotel_ledger': ledger, 'hotel_number': number, 'hotel_digits': digits,
        'hotel_curtain': lambda: velvet_folds(DYE['red'], 128, 128, 5, True), 'hotel_sheet': lambda: velvet_folds(LINEN, 128, 128, 9, None, 7.6), 'hotel_held': held}
if __name__ == '__main__':
    for n, f in MADE.items():
        if not sys.argv[1:] or n in sys.argv[1:]:
            save(f(), f'gui/{n}.png')
    if not sys.argv[1:] or 'particles' in sys.argv[1:]:
        particles()
