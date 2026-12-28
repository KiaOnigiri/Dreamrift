"""The furniture of the hotel, built of boxes (hotel_kit.Piece). The front of every piece looks north, its back is against z = 16.
hotel_tex.py paints the pictures of them, hotel_models.py writes the models; both build the same pieces here, so the two agree."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hotel_kit import *
from hotel_kit import _hash

MAH, WAL, CRE = WOOD['mahogany'], WOOD['walnut'], WOOD['cream']
wood = lambda n='mahogany', base=5.0, **kw: m_wood(WOOD[n], base, name=n, **kw)
brass = m_brass()
DARK = m_flat(tones('050308', '0c080c', '160f12', '221719', '2e2020', n=11), 4, 'dark')
ALL = {}                                                                  # name -> a maker of one piece, or of one for every dye

def piece(name, dyed=False, **states):
    """Registers a maker. states: a name for each look of the piece -> the arguments that make it."""
    def d(f):
        for look, kw in (states or {'': {}}).items():
            ALL[name + ('_' + look if look else '')] = (f, kw, dyed)
        return f
    return d

def make(name, dye=None):
    f, kw, dyed = ALL[name]
    return (f(name, dye, **kw) if dyed else f(name, **kw)).sealed()

# ---- small things that come again and again
def knob(p, x, y, z, w=1, h=1):
    p.box((x, y, z), (x + w, y + h, z + 1), brass, skip=('south',))

def drawer_face(r, base=5.0):
    """The front of a drawer: a shadow line round it, a raised field."""
    def f(img, x, y, w, h):
        for i in range(w):
            put(img, x + i, y, tone(r, 1.5)); put(img, x + i, y + h - 1, tone(r, 6.5 if i else 2.0))
        for j in range(h):
            put(img, x, y + j, tone(r, 1.5)); put(img, x + w - 1, y + j, tone(r, 6.5 if j else 2.0))
        wood_piece(img, x + 1, y + 1, w - 2, h - 2, r, base + 0.5, 'x', x + 3 * y + 1, (1.8, 1.0, -1.4, -1.0), 0.6)
    return f

def on(*parts):
    """Several painters over one face, each at its own place: (dx, dy, w, h, painter)."""
    def f(img, x, y, w, h):
        for dx, dy, ww, hh, g in parts:
            g(img, x + dx, y + dy, ww, hh)
    return f

def hole(r=None, t=1.0):
    """The dark inside of something, darker towards its top."""
    r = r or MAH
    def f(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, tone(r, max(0.0, t + (0.8 if j > h * 0.6 else 0.0) - (0.6 if j == 0 or i == 0 else 0.0))))
    return f

def open_drawer(p, x0, y0, x1, y1, out, r, w):
    """A drawer pulled out by so much: its front, its sides, its bottom."""
    z = 3 - out
    p.box((x0, y0, z - 1), (x1, y1, z), w, over={'north': drawer_face(r)})
    p.box((x0 + 1, y0 + 1, z), (x0 + 2, y1 - 1, 3), w, skip=('north', 'south', 'down'))
    p.box((x1 - 2, y0 + 1, z), (x1 - 1, y1 - 1, 3), w, skip=('north', 'south', 'down'))
    p.box((x0 + 2, y0 + 1, z), (x1 - 2, y0 + 2, 3), wood('mahogany', 3.0), skip=('north', 'south', 'east', 'west'))
    p.box((x0 + 1, y0 + 0.5, z), (x1 - 1, y0 + 1, 3), wood('mahogany', 3.0), skip=('up', 'north', 'south'))

# ================================================================================================ bedroom
@piece('nightstand', closed={'o': False}, open={'o': True})
def nightstand(name, o):
    p = Piece(name, 64, 3)
    w = wood()
    for x in (2, 12):
        p.box((x, 0, 3), (x + 2, 3, 5), w, skip=('up',)); p.box((x, 0, 14), (x + 2, 3, 16), w, skip=('up',))
    p.box((2, 3, 3), (14, 12, 16), w, skip=('up',), over={'north': on((1, 1, 10, 6, hole() if o else drawer_face(MAH)))})
    p.box((1, 12, 2), (15, 13, 16), w)
    if o:
        open_drawer(p, 3, 5, 13, 11, 5, MAH, w)
        knob(p, 7, 7.5, -4, 2)
    else:
        knob(p, 7, 7.5, 2, 2)
    return p

@piece('dresser', closed={'o': False}, open={'o': True})
def dresser(name, o):
    p = Piece(name, 64, 7)
    w = wood()
    for x in (1, 13):
        p.box((x, 0, 3), (x + 2, 2, 5), w, skip=('up',)); p.box((x, 0, 14), (x + 2, 2, 16), w, skip=('up',))
    parts = [(1, 0, 12, 4, drawer_face(MAH)), (1, 4, 12, 4, hole() if o else drawer_face(MAH)), (1, 8, 12, 4, drawer_face(MAH))]
    p.box((1, 2, 3), (15, 15, 16), w, skip=('up',), over={'north': on(*parts)})
    p.box((0, 15, 2), (16, 16, 16), w)
    for y in (4.5, 12.5):
        knob(p, 4, y, 2); knob(p, 11, y, 2)
    if o:
        open_drawer(p, 2, 7, 14, 11, 5, MAH, w)
        knob(p, 4, 8.5, -4); knob(p, 11, 8.5, -4)
    else:
        knob(p, 4, 8.5, 2); knob(p, 11, 8.5, 2)
    return p

def leaf_face(r, lower, left):
    """One leaf of the wardrobe: a long field that runs over both blocks."""
    def f(img, x, y, w, h):
        wood_piece(img, x, y, w, h, r, 5.0, 'y', 5 + left, (0.0 if lower else 1.2, 0.9, 0.0, -1.2), 0.6)
        if lower:
            recess(img, x + 1, y - 2, w - 2, h - 1, r, 1.8, 7.0, top=False)
            raised(img, x + 2, y - 3, w - 4, h - 1, r, 5.5, 'y', 9 + left, top=False)
        else:
            recess(img, x + 1, y + 2, w - 2, h + 3, r, 1.8, 7.0, bottom=y + h)
            raised(img, x + 2, y + 3, w - 4, h + 3, r, 5.5, 'y', 9 + left, bottom=y + h)
    return f

def recess(img, x, y, w, h, r, deep=2.0, light=7.0, top=True, bottom=None):
    y0, y1 = y, y + h
    lim0, lim1 = (y + 2 if not top else y), (bottom if bottom is not None else y1)
    for i in range(w):
        if top:
            put(img, x + i, y0, tone(r, deep))
        if bottom is None:
            put(img, x + i, y1 - 1, tone(r, light))
    for yy in range(lim0, lim1):
        put(img, x, yy, tone(r, deep)); put(img, x + w - 1, yy, tone(r, light if yy > y0 or not top else deep))

def raised(img, x, y, w, h, r, base, along, seed, top=True, bottom=None):
    tmp = new(img.width, img.height + 8)
    wood_piece(tmp, x, max(0, y) , w, h + min(0, y), r, base, along, seed, (2.2 if top else 0.0, 1.5, -1.6 if bottom is None else 0.0, -1.3), 0.6)
    for j in range(h):
        yy = y + j
        if (not top and j < 3) or (bottom is not None and yy >= bottom):
            continue
        for i in range(w):
            if 0 <= yy < img.height:
                put(img, x + i, yy, tmp.getpixel((x + i, yy)))

def coats(lower):
    """What hangs in the wardrobe: a red coat, a dark one, somebody's scarf."""
    def f(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, tone(MAH, 0.6 + (0.5 if i in (0, w - 1) else 0.0)))
        c1, c2, c3 = DYE['red'], DYE['blue'], DYE['yellow']
        top = 3 if not lower else 0
        end1, end2 = (h, h) if not lower else (9, 6)
        for j in range(top, end1):
            spread = min(2, (j - top)) if not lower else 2
            for i in range(1, 6):
                if abs(i - 3) <= spread + 0:
                    put(img, x + i, y + j, tone(c1, 5.0 - abs(i - 2) * 0.8 - (1.0 if i == 3 else 0.0)))
        for j in range(top, end2):
            spread = min(2, (j - top)) if not lower else 2
            for i in range(7, 12):
                if abs(i - 9) <= spread:
                    put(img, x + i, y + j, tone(c2, 5.0 - abs(i - 8) * 0.8 - (1.0 if i == 9 else 0.0)))
        for j in range(top + 1, h if not lower else 4):
            put(img, x + 12, y + j, tone(c3, 5.5 - (j % 3) * 0.5))
        if not lower:
            for i in range(w):
                put(img, x + i, y + 1, tone(BRASS, 5.0 if i % 5 else 7.0))
            for i in (3, 9, 12):
                put(img, x + i, y + 2, tone(BRASS, 7.0))
    return f

@piece('wardrobe', lower={'low': True, 'o': False}, upper={'low': False, 'o': False}, lower_open={'low': True, 'o': True}, upper_open={'low': False, 'o': True})
def wardrobe(name, low, o):
    p = Piece(name, 128, 11)
    w = wood()
    y0, y1 = (2, 16) if low else (0, 13)
    side = m_wood(MAH, 5.0, along='y', name='mahogany', cut='t' if low else 'b')
    if low:
        p.box((0, 0, 1), (16, 2, 16), w)
    else:
        p.box((0, 13, 1), (16, 14, 16), w); p.box((0, 14, 0), (16, 16, 16), w)
    if not o:
        p.box((0, y0, 2), (16, y1, 16), side, skip=('up', 'down', 'north'))
        p.box((1, y0, 1), (8, y1, 2), w, skip=('up', 'down', 'south'), over={'north': leaf_face(MAH, low, 0)}); p.box((8, y0, 1), (15, y1, 2), w, skip=('up', 'down', 'south'), over={'north': leaf_face(MAH, low, 1)})
        p.box((0, y0, 1), (1, y1, 2), w, skip=('up', 'down', 'south')); p.box((15, y0, 1), (16, y1, 2), w, skip=('up', 'down', 'south'))
        if low:
            p.box((6.5, 12, 0), (7.5, 16, 1), brass, skip=('south', 'up')); p.box((8.5, 12, 0), (9.5, 16, 1), brass, skip=('south', 'up'))
        else:
            p.box((6.5, 0, 0), (7.5, 1, 1), brass, skip=('south', 'down')); p.box((8.5, 0, 0), (9.5, 1, 1), brass, skip=('south', 'down'))
    else:
        dim = m_wood(MAH, 1.6, along='y', name='mahogany', cut='tblr')
        p.box((0, y0, 1), (1, y1, 16), side, skip=('up', 'down'), mats={'east': dim}); p.box((15, y0, 1), (16, y1, 16), side, skip=('up', 'down'), mats={'west': dim})
        p.box((1, y0, 14), (15, y1, 16), side, skip=('up', 'down', 'east', 'west'), over={'north': coats(low)})
        inner = wood('mahogany', 2.0)
        if low:
            p.box((1, 2, 2), (15, 2.02, 14), inner, only=('up',))
        else:
            p.box((1, 12.98, 2), (15, 13, 14), DARK, only=('down',))
        p.box((0, y0, -6), (1, y1, 1), w, skip=('up', 'down'), over={'west': leaf_face(MAH, low, 0)}); p.box((15, y0, -6), (16, y1, 1), w, skip=('up', 'down'), over={'east': leaf_face(MAH, low, 1)})
    return p

@piece('table')
def table(name):
    p = Piece(name, 64, 13)
    w = wood()
    p.box((3, 0, 3), (13, 1, 13), w); p.box((5, 1, 5), (11, 2, 11), w, skip=('down',)); p.box((7, 2, 7), (9, 12, 9), w, skip=('up', 'down')); p.box((6, 6, 6), (10, 7, 10), brass)
    p.box((6, 11, 6), (10, 12, 10), w, skip=('up',))
    # a round top: three boards wide, the middle one longest
    top = wood('mahogany', 5.5)
    p.box((3, 12, 1), (13, 14, 15), top); p.box((1, 12, 3), (3, 14, 13), top, skip=('east',)); p.box((13, 12, 3), (15, 14, 13), top, skip=('west',))
    return p

def cloth(d, base=5.0, swell=1.0):
    return m_cloth(DYE[d], base, swell, d)

@piece('armchair', True, plain={'plaid': False}, plaid={'plaid': True})
def armchair(name, d, plaid):
    p = Piece(name, 64, 17)
    c, deep, w = cloth(d), cloth(d, 4.0), wood()
    for x in (2, 12):
        p.box((x, 0, 2), (x + 2, 2, 4), w, skip=('up',)); p.box((x, 0, 12), (x + 2, 2, 14), w, skip=('up',))
    p.box((1, 2, 2), (15, 5, 14), deep, skip=('up',))                     # the frame
    p.box((3, 5, 1), (13, 8, 11), cloth(d, 5.5), skip=('down',))          # the cushion
    for x in (0, 13):                                                     # arms, rolled over at the front
        p.box((x + 0.5, 5, 2), (x + 2.5, 10, 12), c, skip=('down',)); p.box((x, 10, 1), (x + 3, 12, 12), cloth(d, 5.5))
    p.box((2.5, 5, 11), (13.5, 16, 14), c, skip=('down',), over={'north': tufts(d, 11, 11)})    # the back
    p.box((3.5, 16, 11.5), (12.5, 18, 14), c, skip=('down',))
    for x in (1, 13):                                                     # wings
        p.box((x, 12, 8), (x + 2, 17, 13), c, skip=('down',))
    if plaid:
        q = lambda w_, h_: None
        p.box((8.5, 7.7, 0.5), (14, 8.3, 11.2), tartan(d), skip=())                               # a plaid thrown over the seat and an arm
        p.box((12.6, 7, 3), (16.2, 12.5, 10), tartan(d), skip=('down',))
        p.box((8.5, 3.5, 0.4), (14, 8.3, 1), tartan(d), skip=('up',), over={'north': fringe(d)})
    return p

def tufts(d, w, h):
    """Buttons in a back, set crosswise, the cloth drawn in round each."""
    r = DYE[d]
    def f(img, x, y, ww, hh):
        for j in range(hh):
            for i in range(ww):
                u, v = (i - 1.5) / 3.5, (j - 1.5) / 3.0
                a, b = (u + v) % 2.0, (u - v) % 2.0
                k = min(min(a, 2 - a), min(b, 2 - b))                      # how far from a fold
                put(img, x + i, y + j, tone(r, round((3.7 + min(1.0, k * 1.5) * 2.0 - (j / hh) * 0.9) * 2) / 2))
        for j, xs in ((1, (2, 5, 8)), (4, (3, 7)), (7, (2, 5, 8))):
            for i in xs:
                if j < hh:
                    put(img, x + i, y + j, tone(r, 2.2))
    return f

def tartan(d):
    """The hotel's own tartan: green and red with a thread of cream; on a green chair it is blue and red."""
    a, b = (DYE['blue'], DYE['red']) if d in ('green', 'lime', 'cyan') else (DYE['green'], DYE['red'])
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                u, v = (i + 1) % 7, (j + 1) % 7
                t = 4.5 + (0.8 if side == 'up' else 0.0) - (j / max(1, h)) * 0.8
                p, q = u in (0, 1, 2), v in (0, 1, 2)
                c = tone(b, t + 0.8) if p and q else blend(tone(a, t), tone(b, t), 0.55) if p or q else tone(a, t)
                if u == 5 or v == 5:
                    c = blend(c, tone(DYE['yellow'], 7.0), 0.55 if u == 5 and v == 5 else 0.36)
                put(img, x + i, y + j, c)
    return Mat(f, ('tartan', d))

def fringe(d):
    def f(img, x, y, w, h):
        for i in range(w):
            put(img, x + i, y + h - 1, tone(DYE['white'], 8.0 if i % 2 else 5.0))
    return f

@piece('banquette', True, single={'part': 'single'}, left={'part': 'left'}, middle={'part': 'middle'}, right={'part': 'right'})
def banquette(name, d, part):
    p = Piece(name, 64, 19)
    c, deep = cloth(d, 5.5, 0.6), cloth(d, 4.0, 0.6)
    x0, x1 = 0, 16
    skirt = wood()
    ends = []
    if part in ('single', 'left'):
        ends.append(13)
    if part in ('single', 'right'):
        ends.append(1)
    for x in ends:
        p.box((x, 0, 2), (x + 2, 3, 4), brass, skip=('up',)); p.box((x, 0, 12), (x + 2, 3, 14), brass, skip=('up',))
    joined = {'single': (), 'left': ('west',), 'middle': ('east', 'west'), 'right': ('east',)}[part]
    p.box((x0, 3, 2), (x1, 4, 14), skirt, skip=joined + ('up',))
    p.box((x0, 4, 1), (x1, 7, 15), c, skip=joined + ('down',), over={'up': buttons(d), 'north': seams(d), 'south': seams(d)})
    return p

def buttons(d):
    r = DYE[d]
    def f(img, x, y, w, h):
        for i in range(w):
            for j in range(h):
                a, b = (i % 8) - 3.5, ((j + (4 if (i // 8) % 2 else 0)) % 7) - 3
                k = math.hypot(a / 4.0, b / 3.5)
                put(img, x + i, y + j, tone(r, round((7.0 - k * 2.6 - (0.6 if a > 0 and b > 0 else 0.0)) * 2) / 2))
        for i, j in ((0, 3), (8, 3), (0, 10), (8, 10)):
            put(img, x + i, y + j, tone(BRASS, 7)); put(img, x + i, y + j + 1, tone(r, 2.5))
    return f

def seams(d):
    r = DYE[d]
    def f(img, x, y, w, h):
        for i in range(w):
            put(img, x + i, y, tone(r, 7.0)); put(img, x + i, y + h - 1, tone(BRASS, 6.5 if i % 2 else 4.5))
    return f

LIN = m_cloth(LINEN, 6.5, 0.7, 'linen')
@piece('bed', True, head={'part': 'head'}, foot={'part': 'foot'}, head_slept={'part': 'head', 'slept': True})
def bed(name, d, part, slept=False):
    """The foot of the bed stands south, its pillow lies north."""
    p = Piece(name, 128, 23)
    p.backs = False
    w = wood()
    if part == 'head':
        # the headboard: a panel between posts with brass on them
        for x in (0, 14):
            p.box((x, 0, 0), (x + 2, 15, 2), w); p.box((x + 0.5, 15, 0.5), (x + 1.5, 16.5, 1.5), brass, skip=('down',))
        p.box((2, 4, 0), (14, 13, 1), w, skip=('east', 'west', 'up'), over={'south': on((0, 0, 12, 9, board(MAH)))}); p.box((2, 13, 0), (14, 15, 1.5), w, skip=('east', 'west'))
        p.box((0, 3, 2), (16, 5, 16), w, skip=('south', 'up'))
        p.box((1, 5, 1.5), (15, 9, 16), LIN, skip=('south', 'down'))
        p.box((2, 9, 2), (14, 11 if not slept else 10.5, 8), m_cloth(LINEN, 7.5, 1.4, 'pillow'), skip=('down',))
        p.box((0.5, 5, 9), (15.5, 9.6, 16), cloth(d, 5.0, 0.6), skip=('south', 'down', 'north'), over={'up': fold(d), 'east': hem(d), 'west': hem(d)})
        p.box((0.5, 5, 9), (15.5, 9.6, 9.01), LIN, only=('north',))
    else:
        for x in (0, 14):
            p.box((x, 0, 14), (x + 2, 11, 16), w); p.box((x + 0.5, 11, 14.5), (x + 1.5, 12.5, 15.5), brass, skip=('down',))
        p.box((2, 3, 15), (14, 10, 16), w, skip=('east', 'west'), over={'south': on((0, 0, 12, 7, board(MAH)))})
        p.box((0, 3, 0), (16, 5, 14), w, skip=('south', 'north', 'up'))
        p.box((0.5, 5, 0), (15.5, 9.6, 14.6), cloth(d, 5.0, 0.6), skip=('north', 'down'), over={'up': cover(d), 'east': hem(d), 'west': hem(d), 'south': hem(d)})
    return p

def board(r):
    def f(img, x, y, w, h):
        recess(img, x + 1, y + 1, w - 2, h - 2, r); raised(img, x + 2, y + 2, w - 4, h - 4, r, 5.5, 'x', 4)
    return f

def quilt(r, i, j, base=5.5):
    """A quilted coverlet: diamonds that swell."""
    u, v = (i + j) % 8, (i - j) % 8
    d = min(u, 8 - u, v, 8 - v)
    return base - 1.6 if d == 0 else base + (0.8 if d >= 2 else 0.2) + (0.4 if u < 4 and v >= 4 else 0.0)

def cover(d):
    r = DYE[d]
    def f(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                t = quilt(r, i, j) - (0.9 if i in (0, w - 1) else 0.0) - (0.8 if j == h - 1 else 0.0)
                put(img, x + i, y + j, tone(r, t))
        for i in range(w):
            put(img, x + i, y + h - 3, tone(BRASS, 6.5)); put(img, x + i, y + h - 5, tone(BRASS, 5.5))
    return f

def fold(d):
    """The upper end of the coverlet: the sheet turned over it."""
    r = DYE[d]
    def f(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                if j < 3:
                    t = (8.5, 7.5, 6.0)[j] - (0.8 if i in (0, w - 1) else 0.0)
                    put(img, x + i, y + j, tone(LINEN, t))
                else:
                    put(img, x + i, y + j, tone(r, quilt(r, i, j + 9) - (0.9 if i in (0, w - 1) else 0.0) - (1.5 if j == 3 else 0.0)))
    return f

def hem(d):
    r = DYE[d]
    def f(img, x, y, w, h):
        for i in range(w):
            k = (i % 4)
            for j in range(h):
                put(img, x + i, y + j, tone(r, 5.2 - j * 0.45 + (0.6 if k == 1 else -0.8 if k == 3 else 0.0)))
            put(img, x + i, y + h - 1, tone(BRASS, 6.0 if i % 2 else 4.0))
    return f

# ================================================================================================ cloth that hangs
def folds(r, x0, lit=0.0, top=0.0, hem=None):
    """Hanging cloth: folds a few pixels wide, each round, the light on its left; it darkens a little towards the foot. The run repeats every sixteen."""
    prof = (4.2, 5.4, 6.0, 5.4, 4.2, 2.8, 4.6, 5.8, 5.2, 3.8, 2.6, 4.4, 5.6, 6.0, 5.0, 3.0)
    def f(img, x, y, w, h, side='north', seed=0):
        for j in range(h):
            for i in range(w):
                t = prof[(i + x0) % 16] + lit - (0.0 if top else 0.0)
                if side in ('east', 'west'):
                    t = 3.6 + lit
                if side in ('up', 'down'):
                    t = 6.0 if side == 'up' else 1.5
                if hem and side not in ('up', 'down') and j >= h - 3:
                    k = j - (h - 3)
                    put(img, x + i, y + j, tone(BRASS, (6.5, 4.5, 5.5)[k] + (0.8 if (i + x0) % 2 else -0.8)))
                    continue
                put(img, x + i, y + j, tone(r, round(t * 2) / 2))
    return Mat(f, None)

def hung(p, r, x0, x1, y0, y1, z, hem, lit=0.0, ends=()):
    """Cloth from x0 to x1: the folds stand out by turns."""
    out = ((0, 5), (6, 10), (11, 15))
    x = x0
    while x < x1:
        k = x % 16
        seg = next(((a, b) for a, b in out if a <= k < b), None)
        nx = x + (seg[1] - k if seg else 1)
        nx = min(nx, x1)
        zz = z if seg else z + 0.75
        m = folds(r, k, lit, hem=hem)
        p.box((x, y0, zz), (nx, y1, z + 2), m, skip=('up',) if y1 >= 16 else (), seed=k)
        x = nx

@piece('curtain', True, shut={'kind': 'shut'}, shut_hem={'kind': 'shut', 'hem': True}, left={'kind': 'left'}, left_hem={'kind': 'left', 'hem': True}, right={'kind': 'right'}, right_hem={'kind': 'right', 'hem': True}, pelmet={'kind': 'pelmet'})
def curtain(name, d, kind, hem=False):
    p = Piece(name, 64, 29)
    r = DYE[d]
    if kind == 'shut':
        hung(p, r, 0, 16, 0.02 if hem else 0, 16, 13, hem)
    elif kind in ('left', 'right'):
        x0, x1 = (10, 16) if kind == 'left' else (0, 6)
        hung(p, r, x0, x1, 0.02 if hem else 0, 16, 12.5, hem, 0.3)
        if hem:                                                          # held back by a cord
            p.box((x0 - 0.3, 9, 12.2), (x1 + 0.3, 10.5, 14.8), brass, skip=())
            k = x0 + 0.5 if kind == 'left' else x1 - 1.5
            p.box((k, 5, 11.8), (k + 1, 9, 12.6), m_brass(5.0), skip=('south',))
    else:
        # the pelmet: a board with brass along it and swags under it (a hair wider than the cloth it hangs over)
        p.box((-0.04, 15, 11.5), (16.04, 16, 15.5), brass)
        def swag(img, x, y, w, h):
            for i in range(w):
                deep = 4 + int(round(math.sin((i + 0.5) / 8 * math.pi) * 2.2)) if (i % 16) < 16 else 4
                deep = 3 + int(round(abs(math.sin((i + 0.5) / 8 * math.pi)) * 3.0))
                for j in range(h):
                    if j > deep:
                        put(img, x + i, y + j, CLEAR)
                    elif j == deep:
                        put(img, x + i, y + j, tone(BRASS, 7.0 if i % 2 else 5.0))
                    else:
                        u = ((i % 8) + 0.5) / 8
                        put(img, x + i, y + j, tone(r, round((6.4 - j * 0.35 - abs(u - 0.4) * 3.2 + (0.6 if j == 0 else 0.0)) * 2) / 2))
        p.cutout = True
        p.sheet((0, 8, 12), (16, 15, 12), swag, ('north', 'south'))
        p.sheet((-0.04, 8, 11.6), (-0.04, 15, 15.5), lambda img, x, y, w, h: swag(img, x, y, w, h), ('west', 'east')); p.sheet((16.04, 8, 11.6), (16.04, 15, 15.5), lambda img, x, y, w, h: swag(img, x, y, w, h), ('east', 'west'))
    return p

@piece('portiere', True, lower={'low': True}, upper={'low': False})
def portiere(name, d, low):
    """The heavy curtain of a doorway: two halves that meet in the middle."""
    p = Piece(name, 64, 31)
    r = DYE[d]
    for x0, x1, k in ((0, 4, 0), (4, 5, 5), (5, 8, 6), (8, 11, 12), (11, 12, 15), (12, 16, 1)):
        out = k not in (5, 15)
        z0, z1 = (6, 10) if out else (6.8, 9.2)
        y0, y1 = (0.02, 16) if low else (0, 14.5)
        p.box((x0, y0, z0), (x1, y1, z1), folds(r, k, 0.0 if k != 12 else -0.6, hem=low), skip=('up',) if low else (), seed=k)
    if not low:
        p.box((0, 14.5, 7), (16, 16, 9), brass)
        for x in (1, 5.5, 9.5, 14):
            p.box((x, 13.8, 5.6), (x + 1, 16, 10.4), m_brass(7.0), skip=('down',))
    return p

# ================================================================================================ light
def shade_mat(r, on_, base=6.0, r2=None):
    """A lampshade: pleated cloth; lit, it glows from the bulb outward, the dye deepening to its rims."""
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                pleat = 0.5 if (i % 2) else -0.3
                v = (j + 0.5) / h
                if on_:
                    k = max(0.0, 1.0 - abs(v - 0.62) * 1.5) * (1.0 - abs((i + 0.5) / w - 0.5) * 0.7)
                    c = blend(tone(r, 6.4 + pleat * 0.8), tone(WARM, 7.5 + k * 1.5), min(0.94, 0.12 + 0.95 * k * k))
                    if side == 'down':
                        c = tone(WARM, 9.0)
                    elif side == 'up':
                        d = math.hypot(i + 0.5 - w / 2, j + 0.5 - h / 2)
                        c = tone(WARM, 9.5) if d < min(w, h) * 0.30 else blend(tone(r, 6.5), tone(WARM, 7), 0.28)
                else:
                    t = base + pleat + 0.8 - v * 1.8 - (0.6 if i == w - 1 else 0.0)
                    if side == 'up':
                        t = base + 1.0
                    elif side == 'down':
                        t = 2.0
                    c = tone(r, round(t * 2) / 2)
                if side not in ('up', 'down') and (j == h - 1 or j == 0 and h > 2):
                    c = blend(c, tone(BRASS, 6.5 if j else 7.5), 0.55)
                put(img, x + i, y + j, c)
    return Mat(f, None)

@piece('table_lamp', True, lit={'l': True}, unlit={'l': False})
def table_lamp(name, d, l):
    p = Piece(name, 64, 37)
    p.box((5, 0, 5), (11, 1, 11), brass); p.box((6, 1, 6), (10, 2, 10), m_brass(5.5), skip=('down',)); p.box((7, 2, 7), (9, 8, 9), brass, skip=('down', 'up')); p.box((6.5, 4, 6.5), (9.5, 5, 9.5), m_brass(7.0))
    sh = shade_mat(DYE[d], l)
    p.box((4, 8, 4), (12, 11, 12), sh, shade=not l); p.box((5, 11, 5), (11, 14, 11), sh, skip=('down',), shade=not l); p.box((7.5, 14, 7.5), (8.5, 15, 8.5), brass, skip=('down',))
    return p

def opal(on_):
    """Milk glass."""
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                u, v = (i + 0.5) / w - 0.5, (j + 0.5) / h - 0.5
                d = math.hypot(u, v * 0.9)
                c = tone(WARM, 10.0 - d * 4.4) if on_ else tone(LINEN, 6.8 - (u + v) * 2.2 - d * 1.2)
                put(img, x + i, y + j, c)
    return Mat(f, ('opal', on_))

@piece('sconce', lit={'l': True}, unlit={'l': False})
def sconce(name, l):
    p = Piece(name, 64, 41)
    p.box((6, 4, 15), (10, 12, 16), brass, skip=('south',)); p.box((7, 3, 15), (9, 4, 16), brass, skip=('south', 'up'))
    p.box((7.5, 5, 11), (8.5, 6, 15), brass, skip=('south',)); p.box((7.5, 6, 11), (8.5, 8, 12), brass, skip=('down', 'up')); p.box((7, 7.5, 10.5), (9, 8, 12.5), m_brass(7.0))
    sh = shade_mat(DYE['white'], l, 7.0)
    p.box((5, 8, 9), (11, 10, 14.5), sh, shade=not l); p.box((6, 10, 9.8), (10, 13, 13.6), sh, skip=('down',), shade=not l)
    return p

@piece('door_lamp', lit={'l': True}, unlit={'l': False})
def door_lamp(name, l):
    p = Piece(name, 64, 43)
    p.box((5, 5, 15), (11, 12, 16), brass, skip=('south',)); p.box((7, 8, 13.5), (9, 10, 15), brass, skip=('south', 'north'))
    p.box((6, 6, 9.5), (10, 11, 13.5), opal(l), shade=not l)
    p.box((5.5, 11, 9), (10.5, 12, 14), brass); p.box((5.5, 5, 9), (10.5, 6, 14), brass)
    for x in (5.6, 9.9):
        p.box((x, 6, 9.2), (x + 0.5, 11, 9.7), m_brass(5.0), skip=('up', 'down'))
    return p

def crystal(on_):
    def f(img, x, y, w, h):
        pat = """
.a.b.a..b.a.b.a.
.b.c.b..c.b.c.b.
.a.b.a..b.a.b.a.
...a....a...a...
""".strip('\n').split('\n')
        g = tones('5a7690', '86a4bc', 'b4cede', 'dcecf4', 'ffffff', n=11) if not on_ else tones('a07838', 'd0a860', 'f0d8a0', 'fdf2d8', 'ffffff', n=11)
        for j in range(h):
            for i in range(w):
                ch = pat[j][i % 16]
                if ch != '.':
                    put(img, x + i, y + j, tone(g, {'a': 6, 'b': 8.5, 'c': 10}[ch]))
    return f

@piece('chandelier', lit={'l': True}, unlit={'l': False})
def chandelier(name, l):
    p = Piece(name, 64, 47, cutout=True)
    p.box((7.5, 9, 7.5), (8.5, 16, 8.5), brass, skip=('down',)); p.box((6, 14.5, 6), (10, 16, 10), brass)
    p.box((6.5, 5, 6.5), (9.5, 9, 9.5), m_brass(6.5)); p.box((7, 3, 7), (9, 5, 9), m_brass(5.0), skip=('up',)); p.box((7.5, 2, 7.5), (8.5, 3, 8.5), brass, skip=('up',))
    # four arms, a ring between their ends, a candle with a small shade on each
    p.box((2, 5, 7.5), (14, 6, 8.5), brass, skip=()); p.box((7.5, 5, 2), (8.5, 6, 14), brass, skip=())
    sh = shade_mat(DYE['white'], l, 7.0)
    for x, z in ((1.5, 6.5), (11.5, 6.5), (6.5, 1.5), (6.5, 11.5)):
        p.box((x + 0.5, 6, z + 0.5), (x + 2.5, 6.6, z + 2.5), m_brass(7.0)); p.box((x + 1, 6.6, z + 1), (x + 2, 8, z + 2), LIN, skip=('up', 'down'))
        p.box((x, 8, z), (x + 3, 11, z + 3), sh, shade=not l)
    for x0, z0, x1, z1, sd in ((2, 4, 14, 4, ('north', 'south')), (2, 12, 14, 12, ('south', 'north')), (4, 2, 4, 14, ('west', 'east')), (12, 2, 12, 14, ('east', 'west'))):
        p.sheet((x0, 1.5, z0), (x1, 5.5, z1), crystal(l), sd, shade=not l)
    return p

@piece('hearth', lit={'l': True}, unlit={'l': False})
def hearth(name, l):
    """A grate with coals and logs in it. The flames are the game's own (hotel_models.py)."""
    p = Piece(name, 64, 53)
    iron = m_smooth(IRON, 4.0, 0.8, 1.0, 'iron')
    for x in (1, 13):
        p.box((x, 0, 3), (x + 2, 8, 5), iron); p.box((x + 0.5, 8, 3.5), (x + 1.5, 9, 4.5), brass, skip=('down',)); p.box((x, 0, 13), (x + 2, 6, 15), iron)
    p.box((3, 2, 3.5), (13, 3, 4.5), iron, skip=('east', 'west')); p.box((3, 5, 3.5), (13, 6, 4.5), iron, skip=('east', 'west'))
    for x in (4.5, 7.5, 10.5):
        p.box((x, 3, 3.6), (x + 1, 5, 4.4), iron, skip=('up', 'down'))
    def coal(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                k = nz(x + i, y + j, 7, 3, 3)
                if l:
                    c = tone(EMBER, 7.5) if k > 0.62 else tone(EMBER, 5.0) if k > 0.48 else tone(EMBER, 2.5) if k > 0.36 else tone(IRON, 1.5)
                else:
                    c = tone(IRON, 1.0 + round(k * 4))
                put(img, x + i, y + j, c)
    p.box((2, 1, 5), (14, 3, 14), Mat(coal, None), skip=('down',), shade=not l)
    def log(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                g = grain_at(i + seed, j, seed, 'x' if w >= h else 'y', 3, 1.0)
                t = 4.6 + g - (j / h) * 1.6
                c = tone(WOOD['walnut'], t)
                if min(w, h) <= 3 and max(w, h) <= 3:
                    c = tone(WOOD['cream'], 5.5 if (i, j) == (1, 1) else 3.5)
                if l and _hash((x + i) // 2, y + j, 71) > 0.72:
                    c = tone(EMBER, 6.0 + _hash(x + i, y + j, 72) * 2)
                put(img, x + i, y + j, c)
    p.box((3, 3, 6), (13, 6, 9), Mat(log, None), seed=3); p.box((4, 3, 10), (12, 6, 13), Mat(log, None), seed=8); p.box((5, 6, 8), (12, 8.6, 11), Mat(log, None), seed=11)
    return p

# ================================================================================================ on the walls and beside them
def marble(base=6.5):
    def f(img, x, y, w, h, side, seed):
        m_smooth(MARBLE, base, 0.7, 1.0, 'marble').f(img, x, y, w, h, side, seed)
        for j in range(h):                                              # veins
            for i in range(w):
                k = nz(x + i + (y + j) * 0.7, y + j, 91, 5, 5)
                if abs(k - 0.5) < 0.035:
                    put(img, x + i, y + j, tone(MARBLE, base - 1.6))
    return Mat(f, None)

@piece('radiator')
def radiator(name):
    p = Piece(name, 64, 59)
    en = m_smooth(LINEN, 6.5, 1.0, 1.0, 'enamel')
    for i in range(6):
        x = 1.5 + i * 2.25
        p.box((x, 2, 12.5), (x + 1.75, 12.5, 15.5), en)
    p.box((1, 3, 13.5), (15, 4, 14.5), en, skip=('east', 'west')); p.box((1, 10, 13.5), (15, 11, 14.5), en, skip=('east', 'west'))
    p.box((2, 0, 13), (3, 2, 15), en, skip=('up',)); p.box((13, 0, 13), (14, 2, 15), en, skip=('up',))
    p.box((14.8, 2.6, 13.3), (16, 4.2, 14.8), brass)
    return p

@piece('mirror')
def mirror(name):
    p = Piece(name, 64, 61)
    def glass(img, x, y, w, h):
        g = tones('3c5266', '5c7a8e', '86a4b4', 'b0c8d2', 'd6e6ea', 'f6fcfc', n=11)
        for j in range(h):
            for i in range(w):
                t = 4.5 + (h - j) / h * 1.6
                k = (i + j) % 40
                if 9 <= i + j <= 11 or i + j == 13:
                    t += 2.6
                elif i + j == 12:
                    t += 1.2
                put(img, x + i, y + j, tone(g, round(t * 2) / 2))
    p.box((3, 1, 15), (13, 15, 16), brass, skip=('south', 'east', 'west', 'up', 'down'), over={'north': glass})
    p.box((2, 1, 14.4), (3, 15, 16), brass, skip=('south', 'up', 'down')); p.box((13, 1, 14.4), (14, 15, 16), brass, skip=('south', 'up', 'down'))
    p.box((2, 0, 14.4), (14, 1, 16), brass, skip=('south',)); p.box((2, 15, 14.4), (14, 16, 16), brass, skip=('south',)); p.box((6, 15.5, 14), (10, 17, 15.6), m_brass(7.0))
    return p

@piece('coat_rack', lower={'low': True}, upper={'low': False})
def coat_rack(name, low):
    p = Piece(name, 64, 67, cutout=True)
    w = m_wood(WAL, 5.0, along='y', name='walnut', cut='t' if low else 'b')
    ww = wood('walnut')
    if low:
        p.box((7, 1, 7), (9, 16, 9), w, skip=('up', 'down')); p.box((2.5, 0, 7), (13.5, 1.5, 9), ww); p.box((7, 0, 2.5), (9, 1.5, 13.5), ww)
        p.sheet((3, 5, 6.5), (13, 16, 6.5), hanging(False), ('north', 'south'))
    else:
        p.box((7, 0, 7), (9, 13, 9), w, skip=('down',)); p.box((7.25, 13, 7.25), (8.75, 14.5, 8.75), brass, skip=('down',))
        for a, b in (((3, 9.5, 7.5), (13, 10.5, 8.5)), ((7.5, 9.5, 3), (8.5, 10.5, 13))):
            p.box(a, b, brass)
        for x, z in ((2.6, 7.5), (12.4, 7.5), (7.5, 2.6), (7.5, 12.4)):
            p.box((x, 10, z), (x + 1, 12.5, z + 1), brass)
        p.sheet((3, 0, 6.5), (13, 10, 6.5), hanging(True), ('north', 'south'))
        p.box((10.5, 11.8, 5.5), (15.5, 13, 10.5), m_cloth(DYE['black'], 4.5, 0.6, 'black')); p.box((11.4, 13, 6.4), (14.6, 15.4, 9.6), m_cloth(DYE['black'], 5.0, 0.6, 'black'), skip=('down',))      # a bowler
    return p

def hanging(top):
    """A coat on its hook: camel, with a dark collar."""
    a = """
....kk....
...kaak...
..kabbak..
..abccba..
.aabccbaa.
.abbccbba.
.abbkcbba.
.abbccbba.
aabbccbbaa
abbbkcbbba
""" if top else """
abbbccbbba
abbbccbbba
abdbccbdba
abbbccbbba
abbbkcbbba
abbbccbbba
abbbccbbba
abbbccbbba
.bbbccbbb.
.dbbddbbd.
..dd..dd..
"""
    c = DYE['brown']
    return lambda img, x, y, w, h: rows(img, x, y, a, {'k': (DYE['black'], 3), 'a': (c, 5.5), 'b': (c, 6.5), 'c': (c, 4.5), 'd': (c, 3.5)})

@piece('umbrella_stand')
def umbrella_stand(name):
    p = Piece(name, 64, 71)
    cu = m_brass(5.0, tones('2a1008', '4e2010', '7c3a1e', 'a85a32', 'ca8054', 'e4ac82', 'fadcc0', n=11), 'copper')
    p.box((4, 0, 4), (12, 9, 5), cu, skip=()); p.box((4, 0, 11), (12, 9, 12), cu); p.box((4, 0, 5), (5, 9, 11), cu, skip=('north', 'south')); p.box((11, 0, 5), (12, 9, 11), cu, skip=('north', 'south'))
    p.box((5, 0, 5), (11, 1, 11), DARK, skip=('north', 'south', 'east', 'west')); p.box((3.5, 8, 3.5), (12.5, 9, 4.5), brass); p.box((3.5, 8, 11.5), (12.5, 9, 12.5), brass); p.box((3.5, 8, 4.5), (4.5, 9, 11.5), brass, skip=('north', 'south')); p.box((11.5, 8, 4.5), (12.5, 9, 11.5), brass, skip=('north', 'south'))
    p.box((6, 2, 6), (8, 12, 8), folds(DYE['black'], 3), seed=1, turn=((7, 2, 7), 'z', 22.5)); p.box((6.5, 12, 6.5), (7.5, 15, 7.5), wood('walnut'), turn=((7, 2, 7), 'z', 22.5)); p.box((5, 15, 6.5), (7.5, 16, 7.5), wood('walnut'), turn=((7, 2, 7), 'z', 22.5))
    p.box((8.5, 2, 8.5), (10.5, 13, 10.5), folds(DYE['red'], 7), seed=2, turn=((9.5, 2, 9.5), 'z', -22.5)); p.box((9, 13, 9), (10, 17, 10), brass, turn=((9.5, 2, 9.5), 'z', -22.5))
    return p

@piece('plant', lower={'low': True}, upper={'low': False})
def plant(name, low):
    """A palm in a brass-bound pot."""
    p = Piece(name, 128, 73, cutout=True)
    if low:
        pot = m_smooth(DYE['cyan'], 5.0, 1.2, 1.0, 'pot')
        p.box((4.5, 0, 4.5), (11.5, 1, 11.5), brass); p.box((4, 1, 4), (12, 7, 12), pot, skip=('up',)); p.box((3.5, 7, 3.5), (12.5, 9, 4.5), brass); p.box((3.5, 7, 11.5), (12.5, 9, 12.5), brass)
        p.box((3.5, 7, 4.5), (4.5, 9, 11.5), brass, skip=('north', 'south')); p.box((11.5, 7, 4.5), (12.5, 9, 11.5), brass, skip=('north', 'south'))
        soil = lambda img, x, y, w, h, side, seed: [put(img, x + i, y + j, tone(DYE['brown'], 2.0 + round(nz(x + i, y + j, 5, 2, 2) * 3))) for i in range(w) for j in range(h)]
        p.box((4.5, 7, 4.5), (11.5, 8, 11.5), Mat(soil, None), only=('up',))
        p.sheet((0, 8, 8), (16, 16, 8), stems, ('north', 'south'), ((8, 8, 8), 'y', 45, True)); p.sheet((8, 8, 0), (8, 16, 16), stems, ('west', 'east'), ((8, 8, 8), 'y', 45, True))
    else:
        p.sheet((-4, 0, 8), (20, 20, 8), crown, ('north', 'south'), ((8, 0, 8), 'y', 45, True)); p.sheet((8, 0, -4), (8, 20, 20), crown, ('west', 'east'), ((8, 0, 8), 'y', 45, True))
        p.sheet((-3, 0, 8), (19, 18, 8), crown2, ('north', 'south')); 
    return p

def stems(img, x, y, w, h):
    for (bx, tx) in ((7, 4), (8, 8), (9, 12), (7, 6), (8, 10)):
        for j in range(h):
            k = (h - 1 - j) / max(1, h - 1)
            i = bx + (tx - bx) * k * k
            put(img, x + int(round(i)), y + j, tone(LEAF, 5.0 if tx < 8 else 4.0))

def frond(img, x, y, bx, by, ang, ln, bend, r, t, wide=3.2):
    """One feathered leaf: a rib that bends down, leaflets on both its sides."""
    px_, py_ = bx, by
    a = ang
    for k in range(int(ln)):
        px_ += math.cos(a); py_ -= math.sin(a)
        u = k / ln
        a -= bend * (0.4 + u) if math.cos(ang) >= 0 else -bend * (0.4 + u)
        lw = wide * math.sin(min(1.0, u * 1.25 + 0.12) * math.pi) ** 0.8
        for s in (-1, 1):
            for q in range(1, int(round(lw)) + 1):
                ix = px_ + math.cos(a + s * 1.25) * q - math.cos(a) * q * 0.2; iy = py_ - math.sin(a + s * 1.25) * q + math.sin(a) * q * 0.2
                if (k + (0 if s > 0 else 1)) % 2 == 0 or q < lw * 0.6:
                    put(img, x + int(round(ix)), y + int(round(iy)), tone(r, t + (1.3 if s > 0 and math.cos(a) >= 0 or s < 0 and math.cos(a) < 0 else -0.8) - q * 0.12))
        put(img, x + int(round(px_)), y + int(round(py_)), tone(r, t + 2.0))

def crown(img, x, y, w, h):
    tmp = new(w, h)
    for ang, ln, bend, t in ((2.75, 12, 0.10, 3.5), (0.39, 12, 0.10, 3.0), (2.30, 13, 0.075, 4.5), (0.84, 13, 0.075, 4.0), (1.85, 14, 0.05, 5.5), (1.25, 13, 0.05, 5.0)):
        frond(tmp, 0, 0, w / 2 - 0.5, h - 1, ang, ln, bend, LEAF, t)
    img.alpha_composite(tmp, (x, y))

def crown2(img, x, y, w, h):
    tmp = new(w, h)
    for ang, ln, bend, t in ((3.0, 11, 0.12, 3.0), (0.14, 11, 0.12, 2.5), (2.05, 13, 0.06, 5.0), (1.05, 12, 0.06, 4.5), (1.57, 12, 0.02, 6.0)):
        frond(tmp, 0, 0, w / 2 - 0.5, h - 1, ang, ln, bend, LEAF, t)
    img.alpha_composite(tmp, (x, y))

# ================================================================================================ bath
@piece('basin')
def basin(name):
    p = Piece(name, 64, 79)
    po = m_smooth(MARBLE, 7.5, 0.8, 1.0, 'porcelain')
    p.box((6, 0, 7), (10, 9, 13), po, skip=('up',)); p.box((5.5, 0, 6.5), (10.5, 1, 13.5), po)
    p.box((1, 9, 3), (15, 11, 16), po, skip=())
    p.box((1, 11, 3), (15, 14, 5), po, skip=('down',)); p.box((1, 11, 13), (15, 14, 16), po, skip=('down',)); p.box((1, 11, 5), (3, 14, 13), po, skip=('down', 'north', 'south')); p.box((13, 11, 5), (15, 14, 13), po, skip=('down', 'north', 'south'))
    def water(img, x, y, w, h):
        g = tones('4a7a8e', '6a9eb0', '92c0cc', 'c0dfe4', 'eef8f8', n=11)
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, tone(g, 5.0 + (1.5 if (i + j) % 9 in (0, 1) else 0.0) - (1.0 if i == 0 or j == 0 else 0.0)))
    p.box((3, 12, 5), (13, 12.5, 13), po, only=('up',), over={'up': water})
    p.box((7, 14, 13.5), (9, 16, 15.5), brass, skip=('down',)); p.box((7.5, 16, 10), (8.5, 17, 15), brass); p.box((7.5, 15, 10), (8.5, 16, 11), brass, skip=('up',))
    for x in (4, 11):
        p.box((x, 14, 14), (x + 1, 15.5, 15), brass, skip=('down',)); p.box((x - 0.5, 15.5, 13.5), (x + 1.5, 16, 15.5), m_smooth(LINEN, 8, name='tapw'))
    return p

@piece('bath', left={'left': True}, right={'left': False})
def bath(name, left):
    """A tub on lion's feet, two blocks long; the taps are at its right end."""
    p = Piece(name, 128, 83)
    po = m_smooth(MARBLE, 7.5, 0.8, 0.0, 'tub')
    cu = m_brass(5.5, tones('2a1008', '4e2010', '7c3a1e', 'a85a32', 'ca8054', 'e4ac82', 'fadcc0', n=11), 'copper')
    x0, x1 = (0, 15) if left else (1, 16)
    gone = ('west',) if left else ('east',)                               # the side the other half is on
    p.box((x0 + (0 if left else 1), 2, 2), (x1 - (1 if left else 0), 4, 14), cu, skip=gone + ('up',))
    for z in (1, 13):
        p.box((x0 + (0 if left else 0), 4, z), (x1, 10, z + 2), cu, skip=gone, mats={'south' if z == 1 else 'north': po})
    e = 13 if left else 1
    p.box((e, 4, 3), (e + 2, 10, 13), cu, skip=('north', 'south'), mats={'west' if left else 'east': po})
    # the rim, rolled over
    for z in (0.5, 12.5):
        p.box((x0 if left else 0.5, 10, z), (15.5 if left else 16, 11, z + 3), po, skip=gone)
    p.box((12.5 if left else 0.5, 10, 3.5), (15.5 if left else 3.5, 11, 12.5), po, skip=('north', 'south'))
    def water(img, x, y, w, h):
        g = tones('3e7086', '5e96a8', '8abcc8', 'bcdde2', 'f0fafa', n=11)
        for j in range(h):
            for i in range(w):
                k = nz(x + i, y + j, 77, 4, 3)
                foam = nz(x + i, y + j, 78, 5, 4) > 0.62
                put(img, x + i, y + j, tone(LINEN, 8.0 + round(k * 2)) if foam else tone(g, 4.5 + round(k * 3)))
    p.box((0 if left else 3, 8, 3), (13 if left else 16, 8.5, 13), po, only=('up',), over={'up': water})
    for z in (2.5, 11.5):
        k = 12 if left else 2
        p.box((k, 0, z), (k + 2, 2, z + 2), brass, skip=('up',))
    if not left:
        p.box((0.5, 11, 7), (2.5, 14, 9), brass, skip=('down',)); p.box((2.5, 13, 7.5), (5, 14, 8.5), brass, skip=('west',)); p.box((4, 12, 7.5), (5, 13, 8.5), brass, skip=('up',))
        for z in (5, 10):
            p.box((1, 11, z), (2, 12.5, z + 1), brass, skip=('down',))
    else:
        p.box((5, 11, 1), (10, 12, 3), m_cloth(DYE['yellow'], 7.0, 0.6, 'towel')); p.box((5, 5, 0.3), (10, 12, 1), m_cloth(DYE['yellow'], 7.0, 0.6, 'towel'), skip=('up',))
    return p

# ================================================================================================ music, tea, luggage
@piece('piano', left={'left': True}, right={'left': False})
def piano(name, left):
    p = Piece(name, 128, 89)
    gone = ('west',) if left else ('east',)
    r = tones('0c0604', '1e0f0a', '331a10', '4c2817', '683a20', '885230', 'ae7648', n=11)
    w = m_wood(r, 4.5, 0.5, name='ebony', cut='l' if not left else 'r')
    def music(img, x, y, ww, h):
        for i in range(1, ww - 1):
            for j in range(1, h - 1):
                pass
        recess(img, x + (2 if left else 1), y + 1, ww - 3, h - 2, r, 1.0, 6.0); raised(img, x + (3 if left else 2), y + 2, ww - 5, h - 4, r, 5.0, 'x', 5)
    def lower(img, x, y, ww, h):
        recess(img, x + (2 if left else 1), y + 1, ww - 3, h - 2, r, 1.0, 6.0); raised(img, x + (3 if left else 2), y + 2, ww - 5, h - 4, r, 4.5, 'x', 8)
    p.box((0, 0, 9), (16, 9, 16), w, skip=gone + ('up',), over={'north': lower}); p.box((0, 9, 9.5), (16, 15, 16), w, skip=gone + ('up', 'down'), over={'north': music}); p.box((0, 15, 9), (16, 16, 16), w, skip=gone)
    p.box((0, 8.5, 2), (16, 9.5, 9), w, skip=gone + ('south',))
    def keys(img, x, y, ww, h):
        for i in range(ww):
            for j in range(h):
                put(img, x + i, y + j, tone(LINEN, 8.0 if i % 2 == 0 else 6.8) if j < h - 1 else tone(LINEN, 9.0))
        k = [1, 3, 7, 9, 11, 15] if left else [1, 5, 7, 9, 13, 15]
        for i in k:
            for j in range(3):
                put(img, x + i, y + (j), tone(IRON, 1.5 if j else 2.5))
    p.box((0 if left else 1, 9.5, 3), (15 if left else 16, 10.3, 9), LIN, skip=gone + ('down', 'south'), over={'up': (lambda img, x, y, ww, h: keys(img, x, y, ww, h))})
    e = (15, 16) if left else (0, 1)
    p.box((e[0], 9.5, 2.5), (e[1], 11.5, 9.5), w, skip=('down', 'south'))
    p.box((e[0] - (1 if left else 0), 0, 3), (e[1] + (0 if left else 1), 8.5, 5), wood('mahogany', 3.5), skip=('up',))
    p.box((0, 10.3, 8.6), (16, 11, 9.5), m_cloth(DYE['red'], 4.5, 0.3, 'felt'), skip=gone + ('down', 'south'))
    # a sheet of music and a candle-arm
    if left:
        p.box((2, 11, 8.6), (10, 11.6, 9.5), brass)
        def score(img, x, y, ww, h):
            for i in range(ww):
                for j in range(h):
                    put(img, x + i, y + j, tone(PAPER, 9.0 - (0.8 if i == ww // 2 else 0.0)))
            for j in (1, 3, 5):
                for i in range(ww):
                    if i not in (0, ww // 2, ww - 1) and (i * 7 + j * 3) % 5 < 3:
                        put(img, x + i, y + j, tone(PAPER, 4.0))
        p.box((2.5, 11.6, 8.8), (9.5, 17.6, 9.2), m_smooth(PAPER, 8, name='sheet'), over={'north': score}, turn=None)
    else:
        p.box((9, 12, 8), (10, 13, 9.5), brass); p.box((8.5, 13, 7), (10.5, 13.6, 9), brass); p.box((9, 13.6, 7.5), (10, 16, 8.5), LIN, skip=('down',))
    return p

PORC = m_smooth(MARBLE, 8.0, 0.8, 1.0, 'china')
@piece('tea_set', full={'full': True}, empty={'full': False})
def tea_set(name, full):
    p = Piece(name, 64, 97)
    silver = m_brass(6.5, STEEL, 'silver')
    p.box((1, 0, 3), (15, 0.6, 13), silver); p.box((1, 0.6, 3), (15, 1, 3.6), silver, skip=('down',)); p.box((1, 0.6, 12.4), (15, 1, 13), silver, skip=('down',)); p.box((1, 0.6, 3.6), (1.6, 1, 12.4), silver, skip=('down', 'north', 'south')); p.box((14.4, 0.6, 3.6), (15, 1, 12.4), silver, skip=('down', 'north', 'south'))
    rose = lambda img, x, y, w, h: [put(img, x + 1, y + 1, tone(DYE['pink'], 6)), put(img, x + 2, y + 1, tone(DYE['pink'], 7.5)), put(img, x + 2, y + 2, tone(DYE['green'], 7))]
    # the pot
    p.box((8, 0.6, 5.5), (13, 4.6, 10.5), PORC, skip=('down',), over={'north': rose, 'south': rose}); p.box((9, 4.6, 6.5), (12, 5.4, 9.5), PORC, skip=('down',)); p.box((10, 5.4, 7.5), (11, 6.4, 8.5), brass, skip=('down',))
    p.box((6.6, 2.4, 7.5), (8, 3.4, 8.5), PORC, skip=('east',)); p.box((6.2, 3.4, 7.5), (7.2, 4.6, 8.5), PORC); p.box((13, 1.6, 7.5), (14, 4, 8.5), brass, skip=('west',))
    # two cups on their saucers
    tea = m_flat(tones('2a1206', '4e230c', '783a14', 'a65a22', 'cc8238', n=11), 5, 'tea')
    for x, z in ((2.2, 4), (2.8, 8.6)):
        p.box((x, 0.6, z), (x + 3.4, 1, z + 3.4), PORC, skip=('down',)); p.box((x + 0.7, 1, z + 0.7), (x + 2.7, 2.8, z + 2.7), PORC, skip=('down',), mats={'up': tea if full else m_flat(MARBLE, 5, 'dregs')})
    return p

def suitcase(p, x0, y0, z0, x1, y1, z1, r, o, straps=True, tags=True):
    le = m_smooth(r, 5.0, 0.8, 1.0, 'case' + p.name)
    mid = y0 + round((y1 - y0) * 0.62)
    w = x1 - x0
    def front(img, x, y, ww, h):
        for i in range(ww):
            put(img, x + i, y, tone(r, 7.0)); put(img, x + i, y + h - 1, tone(r, 2.5))
        if straps:
            for i in (2, ww - 4):
                for j in range(h):
                    put(img, x + i, y + j, tone(LEATHER, 7.0)); put(img, x + i + 1, y + j, tone(LEATHER, 5.0))
    def label(img, x, y, ww, h):
        front(img, x, y, ww, h)
        if tags and ww > 9 and h > 3:
            put(img, x + 5, y + 1, tone(PAPER, 9)); put(img, x + 6, y + 1, tone(PAPER, 9)); put(img, x + 5, y + 2, tone(DYE['red'], 6)); put(img, x + 6, y + 2, tone(PAPER, 8)); put(img, x + 8, y + 2, tone(DYE['blue'], 6.5)); put(img, x + 9, y + 2, tone(DYE['blue'], 5.0))
    if not o:
        p.box((x0, y0, z0), (x1, y1, z1), le, over={'north': label, 'south': front, 'up': lambda img, x, y, ww, h: [put(img, x + i + k, y + j, tone(LEATHER, 7.5 - 2 * k)) for i in (2, ww - 4) for k in (0, 1) for j in range(h)] if straps else None})
        p.box((x0 - 0.1, mid, z0 - 0.1), (x1 + 0.1, mid + 0.6, z1 + 0.1), m_brass(5.0), skip=('up', 'down'))
    else:
        lining = m_cloth(DYE['pink'], 6.5, 0.5, 'lining')
        p.box((x0, y0, z0), (x1, mid, z0 + 1), le, over={'north': front}, mats={'south': lining}); p.box((x0, y0, z1 - 1), (x1, mid, z1), le, mats={'north': lining})
        p.box((x0, y0, z0 + 1), (x0 + 1, mid, z1 - 1), le, skip=('north', 'south'), mats={'east': lining}); p.box((x1 - 1, y0, z0 + 1), (x1, mid, z1 - 1), le, skip=('north', 'south'), mats={'west': lining})
        p.box((x0 + 1, y0, z0 + 1), (x1 - 1, y0 + 1, z1 - 1), lining, skip=('north', 'south', 'east', 'west'))
        ln = y1 - mid
        p.box((x0, mid, z1), (x1, mid + (z1 - z0), z1 + ln), le, over={'south': front}, mats={'north': lining})
        for x, wd, col, hh in ((x0 + 1.5, (w - 4) * 0.45, 'white', 1.4), (x0 + 2 + (w - 4) * 0.5, (w - 4) * 0.42, 'blue', 1.0)):
            p.box((x, y0 + 1, z0 + 1.6), (x + wd, y0 + 1 + hh, z1 - 1.6), m_cloth(DYE[col], 7.0 if col == 'white' else 5.5, 0.7, col), skip=('down',))
    for x in (x0 + w * 0.22, x1 - w * 0.22 - 1):
        p.box((x, mid - 1, z0 - 0.5), (x + 1, mid + 0.8 if not o else mid, z0), brass, skip=('south',))
    c = (x0 + x1) / 2
    p.box((c - 2, mid - 0.2, z0 - 1), (c + 2, mid + 0.6, z0 - 0.4), m_smooth(LEATHER, 4, name='grip')); p.box((c - 2, mid - 0.2, z0 - 0.5), (c - 1.4, mid + 0.6, z0), brass, skip=('south', 'north')); p.box((c + 1.4, mid - 0.2, z0 - 0.5), (c + 2, mid + 0.6, z0), brass, skip=('south', 'north'))

@piece('suitcase_small', closed={'o': False}, open={'o': True})
def suitcase_small(name, o):
    p = Piece(name, 64, 101); suitcase(p, 3, 0, 4, 13, 5, 12, DYE['red'], o, False); return p
@piece('suitcase_medium', closed={'o': False}, open={'o': True})
def suitcase_medium(name, o):
    p = Piece(name, 64, 103); suitcase(p, 1, 0, 3, 15, 7, 13, LEATHER, o); return p
@piece('suitcase_large', closed={'o': False}, open={'o': True})
def suitcase_large(name, o):
    p = Piece(name, 128, 107); suitcase(p, 0, 0, 2, 16, 11, 14, DYE['green'], o); return p

# ================================================================================================ the desk
@piece('bell', up={'down': False}, down={'down': True})
def bell(name, down):
    p = Piece(name, 64, 109)
    p.box((4, 0, 4), (12, 1, 12), wood('walnut', 3.5)); p.box((4.5, 1, 4.5), (11.5, 2, 11.5), m_brass(5.0), skip=('down',))
    d = m_brass(7.0)
    p.box((5, 2, 5), (11, 4, 11), d, skip=('down',)); p.box((6, 4, 6), (10, 5, 10), d, skip=('down',))
    y = 5 if not down else 4.6
    p.box((7.5, y, 7.5), (8.5, y + 1, 8.5), m_brass(8.0), skip=('down',))
    return p

@piece('key_rack')
def key_rack(name):
    """The board behind the desk: nine hooks. The keys on them are drawn by hand (client)."""
    p = Piece(name, 64, 113)
    r = WAL
    def face_(img, x, y, w, h):
        wood_piece(img, x, y, w, h, r, 5.0, 'x', 5, (1.4, 0.9, -1.2, -1.0), 0.5)
        for a in range(3):
            for b in range(3):
                X, Y = x + 1 + a * 5, y + 1 + b * 5
                for i in range(4):
                    for j in range(4):
                        put(img, X + i, Y + j, tone(r, 2.5 if i == 0 or j == 0 else 3.6 if i < 3 and j < 3 else 6.4))
    p.box((0, 0, 14.6), (16, 16, 16), wood('walnut'), skip=('south',), over={'north': face_})
    for a in range(3):
        for b in range(3):
            x, y = 14 - a * 5 - 1.2, 13.0 - b * 5
            p.box((x, y, 13.6), (x + 0.8, y + 0.8, 14.6), m_brass(7.0), skip=('south',)); p.box((x, y + 0.8, 13.6), (x + 0.8, y + 1.4, 14.1), m_brass(7.5), skip=('down',))
    return p

@piece('guest_book')
def guest_book(name):
    p = Piece(name, 64, 127)
    red = m_smooth(DYE['red'], 4.5, 0.7, 1.0, 'cover')
    p.box((2, 0, 3), (14, 0.6, 13), red)
    def page(left):
        def f(img, x, y, w, h):
            for i in range(w):
                for j in range(h):
                    d = i if not left else w - 1 - i
                    put(img, x + i, y + j, tone(PAPER, 9.0 - (1.6 if d == 0 else 0.8 if d == 1 else 0.0)))
            for j in range(1, h - 1, 2):
                n = 3 + int(_hash(j, left, 5) * 2.4)
                for i in range(1, 1 + n):
                    if i < w - 1:
                        put(img, x + (i if not left else i), y + j, tone(DYE['blue'], 3.5 + (i % 2)))
        return f
    pg = m_smooth(PAPER, 8.0, 0.5, 0.6, 'leaves')
    p.box((2.5, 0.6, 3.5), (8, 2, 12.5), pg, skip=('down',), over={'up': page(False)}); p.box((8, 0.6, 3.5), (13.5, 2, 12.5), pg, skip=('down', 'west'), over={'up': page(True)})
    p.box((7.5, 2, 2.6), (8.5, 2.1, 12.5), m_cloth(DYE['blue'], 5, 0.3, 'ribbon'), skip=('down',)); p.box((7.5, 0.4, 2.4), (8.5, 2.1, 2.6), m_cloth(DYE['blue'], 5, 0.3, 'ribbon'))
    p.box((11, 2, 5), (12, 2.6, 11), m_brass(7.0), turn=((11.5, 2, 8), 'y', 22.5))
    return p

@piece('booklets')
def booklets(name):
    p = Piece(name, 64, 131)
    p.box((4, 0, 4), (12, 1, 12), wood('mahogany')); p.box((4, 1, 11), (12, 6, 12), wood('mahogany'), skip=('down',)); p.box((4, 1, 5), (5, 3, 11), wood('mahogany'), skip=('down',)); p.box((11, 1, 5), (12, 3, 11), wood('mahogany'), skip=('down',))
    def cover(img, x, y, w, h):
        for i in range(w):
            for j in range(h):
                put(img, x + i, y + j, tone(DYE['red'], 5.5 - (0.8 if i == w - 1 else 0.0) + (0.8 if i == 0 else 0.0)))
        rows(img, x + 1, y + 1, "gggg\n.gg.\n....\n.cc.", {'g': (BRASS, 7), 'c': (PAPER, 8)})
    for k, z in enumerate((9.6, 8.2, 6.8, 5.4)):
        p.box((5, 1, z), (11, 6.6 - k * 0.25, z + 1.2), m_smooth(PAPER, 8.0, 0.4, 0.5, 'leaves2'), skip=('down',), over={'north': cover})
    return p

@piece('vending', lower_lit={'low': True, 'l': True}, lower_unlit={'low': True, 'l': False}, upper_lit={'low': False, 'l': True}, upper_unlit={'low': False, 'l': False})
def vending(name, low, l):
    """The machine on the landing: red enamel, a lit pane with cups behind it, a slot for tips, a tray."""
    p = Piece(name, 128, 137)
    red = m_smooth(DYE['red'], 5.0, 0.8, 0.0, 'enamel')
    def side(img, x, y, w, h):
        """A sheet of the case that runs over both blocks: pressed in along its rim, with a screw in each corner, and the brass of the front carried round it."""
        r, a, b = DYE['red'], x + 1, x + w - 2
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, tone(r, round((6.0 - (j + (15 if low else 0)) / 30 * 1.8 + (0.5 - (i + 0.5) / w) * 0.8) * 2) / 2))
        y0, y1 = (y + 2 if not low else y - 9), (y + h + 9 if not low else y + h - 5)
        for yy in range(max(y, y0), min(y + h, y1 + 1)):
            for xx, t in ((a, 3.0), (a + 1, 6.6), (b - 1, 3.2), (b, 6.8)):
                put(img, xx, yy, tone(r, t))
        for xx in range(a, b + 1):
            for yy, t in ((y0, 3.0), (y0 + 1, 6.8), (y1 - 1, 3.0), (y1, 6.8)):
                if y <= yy < y + h and not (yy in (y0 + 1, y1 - 1) and xx in (a, b)):
                    put(img, xx, yy, tone(r, t))
        for xx in (a + 3, b - 3):
            yy = y0 + 3 if not low else y1 - 3
            put(img, xx, yy, tone(BRASS, 7.5)); put(img, xx + 1, yy, tone(r, 2.5)); put(img, xx, yy + 1, tone(r, 2.5))
        if low:
            for xx in range(x, x + w):
                put(img, xx, y + h - 1, tone(IRON, 2)); put(img, xx, y + h - 2, tone(BRASS, 6.5 if (xx - x) % 4 else 8))
    round_ = {'east': side, 'west': side, 'south': side}
    if low:
        def f(img, x, y, w, h):
            for i in range(w):
                put(img, x + i, y + h - 1, tone(IRON, 2)); put(img, x + i, y + h - 2, tone(BRASS, 6.5 if i % 4 else 8)); put(img, x + i, y, tone(BRASS, 7))
            # the tray the cup comes out in, and its flap
            for i in range(3, 10):
                for j in range(4, 10):
                    put(img, x + i, y + j, tone(IRON, 1.0 if j < 8 else 2.5))
                put(img, x + i, y + 3, tone(BRASS, 8)); put(img, x + i, y + 10, tone(BRASS, 5))
            for j in range(3, 11):
                put(img, x + 2, y + j, tone(BRASS, 7)); put(img, x + 10, y + j, tone(BRASS, 5))
            rows(img, x + 11, y + 3, ".bb.\nbkkb\nbkkb\n.bb.\n.dd.\n.dd.", {'b': (BRASS, 7), 'k': (IRON, 2), 'd': (BRASS, 5)})
        p.box((0, 0, 2), (16, 16, 16), red, skip=('up',), over={'north': f, **round_}); p.box((0, 0, 1), (16, 2, 2), m_smooth(IRON, 4, name='foot'), skip=('south',)); p.box((3, 4, 1), (10, 5, 2), brass, skip=('south',))
    else:
        def f(img, x, y, w, h):
            for i in range(w):
                for j in range(h):
                    if 1 <= i <= w - 2 and 4 <= j <= 12:
                        c = tone(WARM, 8.5 - abs(i - 7.5) * 0.25 - (j - 4) * 0.12) if l else tone(DYE['blue'], 1.6 + (h - j) * 0.08)
                        put(img, x + i, y + j, c)
            for i in range(1, w - 1):
                put(img, x + i, y + 3, tone(BRASS, 7)); put(img, x + i, y + 13, tone(BRASS, 5)); put(img, x + i, y + 8, tone(BRASS, 5.5))
            for j in range(3, 14):
                put(img, x, y + j, tone(BRASS, 7)); put(img, x + w - 1, y + j, tone(BRASS, 5))
            cup = "w..w\nwwww\n.ww."
            for k, (i, j, c) in enumerate(((2, 5, 'white'), (7, 5, 'pink'), (11, 5, 'white'), (2, 10, 'white'), (7, 10, 'brown'), (11, 10, 'white'))):
                rows(img, x + i, y + j, "wwww\nwwwv\n.wv." if c != 'brown' else ".pp.\npwwp\npwwp", {'w': (DYE[c] if c != 'brown' else PAPER, 9 if l else 5), 'v': (DYE[c], 7 if l else 4), 'p': (DYE['red'], 7 if l else 4)})
            rows(img, x + 2, y + 1, "b.bbb.bb.b.b", {'b': (BRASS, 8)})
        p.box((0, 0, 2), (16, 15, 16), red, skip=('down',), over={'north': f, **round_}); p.box((0, 13.5, 1.4), (16, 15, 2), brass, skip=('south',)); p.box((2, 15, 3), (14, 16, 15), red, skip=('down',))
    return p

@piece('radio', lit={'l': True}, unlit={'l': False})
def radio(name, l):
    p = Piece(name, 64, 139)
    w = wood('walnut')
    def f(img, x, y, ww, h):
        for i in range(1, ww - 1):
            for j in range(1, h):
                pass
        for i in range(2, 7):                                            # the cloth over the speaker
            for j in range(1, 6):
                put(img, x + i, y + j, tone(DYE['yellow'], 4.0 + ((i + j) % 2) * 1.2 - j * 0.2))
        for i in (3, 5):
            for j in range(1, 6):
                put(img, x + i, y + j, tone(WAL, 6))
        for i in range(8, 11):
            for j in range(1, 4):
                put(img, x + i, y + j, tone(WARM, 9.0 - (j - 1)) if l else tone(PAPER, 5.5 - j * 0.4))
        put(img, x + 9, y + 2, tone(DYE['red'], 6)); put(img, x + 9, y + 1, tone(DYE['red'], 6))
        for i in range(ww):
            put(img, x + i, y + h - 1, tone(WAL, 2.5))
    p.box((2, 0, 5.5), (14, 7, 12), w, skip=('up',), over={'north': f}); p.box((3, 7, 5.5), (13, 8, 12), w, skip=('down',)); p.box((4.5, 8, 5.5), (11.5, 9, 12), w, skip=('down',))
    for x in (4, 7.5, 11):
        p.box((x, 0.8, 5), (x + 1, 1.8, 5.5), brass, skip=('south',))
    return p

@piece('clock')
def clock(name):
    """The clock with thirteen hours. Its hands are drawn by hand (client)."""
    p = Piece(name, 64, 149)
    def dial(img, x, y, w, h):
        for i in range(w):
            for j in range(h):
                d = math.hypot(i + 0.5 - w / 2, j + 0.5 - h / 2)
                if d <= 7.3:
                    put(img, x + i, y + j, tone(BRASS, 7.5 - (i + j) * 0.14) if d > 6.2 else tone(IRON, 2.5) if d > 5.7 and False else tone(PAPER, 9.2 - (i + j) * 0.05))
                else:
                    put(img, x + i, y + j, CLEAR)
        for k in range(13):
            a = k / 13 * 2 * math.pi
            X, Y = x + w / 2 + math.sin(a) * 5.0 - 0.5, y + h / 2 - math.cos(a) * 5.0 - 0.5
            put(img, int(round(X)), int(round(Y)), tone(DYE['red'], 6) if k == 0 else tone(IRON, 2.5 if k % 3 == 0 else 5.0))
    p.cutout = True
    none = Mat(lambda *q: None, None)
    p.box((1, 1, 14.4), (15, 15, 16), none, only=('north',), over={'north': dial})
    p.box((1, 1, 15.9), (15, 15, 15.98), none, only=('south',), over={'south': lambda img, x, y, w, h: [put(img, x + i, y + j, tone(MAH, 3.0 - (0.8 if math.hypot(i - 6.5, j - 6.5) > 6.2 else 0.0)))
        for i in range(w) for j in range(h) if math.hypot(i - 6.5, j - 6.5) <= 7.3]})
    for a, b in (((4, 0.8, 14.6), (12, 2, 16)), ((4, 14, 14.6), (12, 15.2, 16)), ((0.8, 4, 14.6), (2, 12, 16)), ((14, 4, 14.6), (15.2, 12, 16)), ((2, 2, 14.8), (4, 4, 16)), ((12, 2, 14.8), (14, 4, 16)), ((2, 12, 14.8), (4, 14, 16)), ((12, 12, 14.8), (14, 14, 16))):
        p.box(a, b, m_brass(5.5), skip=('south',))
    p.box((7, 15.2, 14.4), (9, 16, 15.6), brass)
    return p

# ================================================================================================ what only the hotel has
@piece('phone')
def phone(name):
    p = Piece(name, 64, 151)
    bk = m_smooth(DYE['black'], 4.5, 1.2, 1.4, 'bakelite')
    p.box((4, 0, 5), (12, 1, 12), bk); p.box((4.5, 1, 6), (11.5, 3, 11.5), bk, skip=('down',)); p.box((5.5, 3, 7.5), (10.5, 5, 11), bk, skip=('down',))
    def dial(img, x, y, w, h):
        rows(img, x + 1, y, ".www.\nwkwkw\nwwrww\nwkwkw\n.www.", {'w': (LINEN, 8), 'k': (IRON, 2), 'r': (BRASS, 7)})
    p.box((4.5, 1, 5), (11.5, 1.4, 6), brass, skip=('down', 'south'))
    p.box((5, 1.2, 4.6), (11, 6.2, 5.2), bk, over={'north': dial}, turn=((8, 1.2, 5), 'x', -45), skip=('south',))
    for x in (5.6, 9.4):
        p.box((x, 5, 8.6), (x + 1, 6, 9.8), brass, skip=('down',))
    p.box((3, 5.6, 8.4), (13, 6.6, 10), bk); p.box((2.6, 4.4, 8), (4.8, 6.2, 10.4), bk); p.box((11.2, 4.4, 8), (13.4, 6.2, 10.4), bk)
    return p

@piece('dollhouse')
def dollhouse(name):
    """The board the doll's house stands on; the house itself is the room, very small (client)."""
    p = Piece(name, 64, 157)
    p.box((0, 0, 0), (16, 1, 16), wood('mahogany')); p.box((0.5, 1, 0.5), (15.5, 2, 15.5), wood('mahogany', 3.5), skip=('down',))
    for a, b in (((0, 1, 0), (16, 1.6, 0.5)), ((0, 1, 15.5), (16, 1.6, 16)), ((0, 1, 0.5), (0.5, 1.6, 15.5)), ((15.5, 1, 0.5), (16, 1.6, 15.5))):
        p.box(a, b, brass, skip=('down',))
    return p

@piece('lift_door', lower_left={'low': True, 'left': True}, lower_right={'low': True, 'left': False}, upper_left={'low': False, 'left': True}, upper_right={'low': False, 'left': False},
       lower_left_open={'low': True, 'left': True, 'o': True}, lower_right_open={'low': True, 'left': False, 'o': True}, upper_left_open={'low': False, 'left': True, 'o': True}, upper_right_open={'low': False, 'left': False, 'o': True})
def lift_door(name, low, left, o=False):
    """Brass leaves with a rising sun beaten into them, that slide into the wall."""
    p = Piece(name, 64, 163)
    def f(back):
        def g(img, x, y, w, h):
            for i in range(w):
                for j in range(h):
                    # the middle of the sun is at the meeting edge of the leaves, a third up the lower one
                    side = (15 - i if (left != back) else i)             # 0 at the meeting edge
                    I = side + 0.5 if w == 16 else side + 0.5
                    Y = (h - j - 0.5) + (0 if low else 16)
                    dy = Y - 6.0
                    d = math.hypot(I, dy); a = math.degrees(math.atan2(dy, I))
                    t = 5.0
                    if side == 15 or side == 0 and False:
                        t = 3.5
                    elif low and Y < 1 or not low and Y > 31:
                        t = 3.0
                    elif low and Y < 2 or not low and Y > 30:
                        t = 7.5
                    elif d < 3.6:
                        t = 8.6 - d * 0.5
                    elif d < 4.6:
                        t = 2.5
                    elif dy >= 0:
                        k = int((a + 0.01) / 11.25)
                        fr = ((a + 0.01) / 11.25) % 1.0
                        t = (6.8 if k % 2 == 0 else 4.6) + (0.6 - fr) * 1.0 - d * 0.02
                    else:
                        t = 5.4 + (0.6 if int(Y) % 2 else -0.6)
                    if side == 0:
                        t -= 1.6
                    put(img, x + i, y + j, tone(BRASS, round(t * 2) / 2))
        return g
    if not o:
        p.box((0, 0, 7), (16, 16, 9), m_brass(5.0), skip=('up',) if low else ('down',), over={'north': f(False), 'south': f(True)})
    else:
        x0 = 14.5 if left else 0
        p.box((x0, 0, 7), (x0 + 1.5, 16, 9), m_brass(5.0), skip=('up',) if low else ('down',))
    return p

@piece('lift_panel')
def lift_panel(name):
    p = Piece(name, 64, 167)
    def f(img, x, y, w, h):
        for k in range(14):
            a, b = k % 2, k // 2
            X, Y = x + 2 + a * 4, y + h - 3 - b * 2
            on_ = k == 11
            put(img, X, Y, tone(WARM, 9.5) if on_ else tone(LINEN, 8)); put(img, X + 1, Y, tone(WARM, 7.5) if on_ else tone(LINEN, 5.5))
        for i in range(2, 8):
            put(img, x + i, y + 1, tone(IRON, 1.5))
        put(img, x + 6, y + 1, tone(EMBER, 8))
    p.box((3, 0, 15), (13, 16, 16), brass, skip=('south',), over={'north': f})
    p.box((3.5, 0.5, 14.7), (12.5, 1.2, 15), m_brass(8.0), skip=('south',)); p.box((3.5, 14.8, 14.7), (12.5, 15.5, 15), m_brass(8.0), skip=('south',))
    return p

@piece('lift_dial')
def lift_dial(name):
    """The half-round dial over the lift. Its hand is drawn by hand (client)."""
    p = Piece(name, 64, 173, cutout=True)
    def dial(img, x, y, w, h):
        for i in range(w):
            for j in range(h):
                d = math.hypot(i + 0.5 - 8, h - j - 0.5)
                if d < 7.9:
                    put(img, x + i, y + j, tone(BRASS, 7.6 - (i + j) * 0.12) if d > 6.7 else tone(PAPER, 9.0 - d * 0.1))
        for k in range(9):
            a = math.pi * (k + 0.5) / 9
            put(img, x + int(8 - math.cos(a) * 5.6), y + h - 1 - int(math.sin(a) * 5.6), tone(IRON, 2.5))
        for i in range(w):
            put(img, x + i, y + h - 1, tone(BRASS, 5.0))
        put(img, x + 7, y + h - 2, tone(BRASS, 8)); put(img, x + 8, y + h - 2, tone(BRASS, 6))
    none = Mat(lambda *q: None, None)
    p.box((0, 4, 14.6), (16, 12, 16), none, only=('north',), over={'north': dial})
    p.box((0, 3.4, 14.4), (16, 4.2, 16), brass, skip=('south',)); p.box((0, 4.2, 14.8), (1.4, 8, 16), brass, skip=('south', 'down')); p.box((14.6, 4.2, 14.8), (16, 8, 16), brass, skip=('south', 'down')); p.box((1.4, 8, 14.8), (3, 10, 16), brass, skip=('south',)); p.box((13, 8, 14.8), (14.6, 10, 16), brass, skip=('south',)); p.box((3, 10, 14.8), (5.6, 11.4, 16), brass, skip=('south',)); p.box((10.4, 10, 14.8), (13, 11.4, 16), brass, skip=('south',)); p.box((5.6, 11.2, 14.8), (10.4, 12.2, 16), brass, skip=('south',))
    return p

@piece('plate')
def plate(name):
    p = Piece(name, 64, 179)
    def f(img, x, y, w, h):
        for i in range(w):
            for j in range(h):
                t = 7.2 - (i + j) * 0.18
                if i in (0, w - 1) or j in (0, h - 1):
                    t = 8.5 if j == 0 or i == 0 else 4.0
                elif i in (1, w - 2) or j in (1, h - 2):
                    t = 3.8 if j == 1 or i == 1 else 6.8
                put(img, x + i, y + j, tone(BRASS, round(t * 2) / 2))
    p.box((3, 5, 15.2), (13, 11, 16), brass, skip=('south',), over={'north': f})
    for x in (3.4, 11.8):
        p.box((x, 7.6, 14.9), (x + 0.8, 8.4, 15.2), m_brass(8.0), skip=('south',))
    return p

# ================================================================================================ pictures
def canvas(n):
    """Twelve small pictures, fourteen by twelve. When nobody looks, one becomes another."""
    img = new(14, 12)
    P = lambda x, y, c: put(img, x, y, c)
    def sky(r, a, b, h=12):
        for y in range(h):
            for x in range(14):
                P(x, y, tone(r, a + (b - a) * y / max(1, h - 1)))
    N, B, W, Y, G, R = DYE['blue'], DYE['brown'], LINEN, WARM, DYE['green'], DYE['red']
    if n == 0:                                                           # the moon over the sea
        sky(N, 1.5, 5.0, 7)
        for y in range(7, 12):
            for x in range(14):
                P(x, y, tone(N, 3.4 - (y - 7) * 0.4 + (1.8 if 8 <= x <= 10 and (x + y) % 2 else 0.0) + (0.6 if (x * 3 + y * 5) % 11 == 0 else 0.0)))
        for x, y in ((8, 1), (9, 1), (10, 1), (7, 2), (8, 2), (9, 2), (10, 2), (11, 2), (7, 3), (8, 3), (9, 3), (10, 3), (11, 3), (8, 4), (9, 4), (10, 4)):
            P(x, y, tone(PAPER, 10 - (x - 7) * 0.4))
        rows(img, 2, 5, "..b..\n.bbb.\nkkkkk\n.kkk.", {'b': (W, 7), 'k': (B, 2)})
    elif n == 1:                                                         # the hotel by night
        sky(DYE['purple'], 1.0, 4.0)
        for y in range(3, 12):
            for x in range(3, 11):
                P(x, y, tone(R, 3.6 - (x - 3) * 0.15))
        for x in range(2, 12):
            P(x, 3, tone(PAPER, 6)); P(x, 11, tone(G, 2))
        rows(img, 5, 1, ".yy.\nrrrr", {'y': (Y, 8), 'r': (R, 5)})
        for y in (5, 7, 9):
            for x in (4, 6, 8):
                P(x, y, tone(Y, 8.5) if (x, y) != (8, 7) else tone(N, 1)); P(x + 1, y, tone(Y, 6.5) if (x, y) != (8, 7) else tone(N, 1))
        P(6, 10, tone(B, 2)); P(7, 10, tone(B, 2)); P(6, 9, tone(B, 3)); P(7, 9, tone(B, 3)); P(12, 1, tone(PAPER, 9)); P(1, 2, tone(PAPER, 7))
    elif n == 2:                                                         # a door in a field
        sky(DYE['light_blue'], 9.5, 7.0, 7)
        for y in range(7, 12):
            for x in range(14):
                P(x, y, tone(G, 7.5 - (y - 7) * 0.7 + (0.9 if (x * 5 + y * 3) % 7 == 0 else 0.0)))
        rows(img, 5, 2, "wwww\nwrrw\nwrrw\nwrkw\nwrrw\nwrrw\nwrrw", {'w': (MAH, 7), 'r': (MAH, 4), 'k': (BRASS, 8)})
        for x in range(4, 11):
            P(x, 9, tone(G, 4))
    elif n == 3:                                                         # a gentleman without a face
        sky(DYE['green'], 1.5, 3.0)
        rows(img, 3, 1, "..kkkk..\n..kkkk..\n.kkkkkk.\n..ssss..\n..ssss..\n..ssss..\n...ss...\n.kkwwkk.\nkkkwwkkk\nkkkkrkkk\nkkkkkkkk", {'k': (DYE['black'], 2.5), 's': (PAPER, 6.5), 'w': (W, 8), 'r': (R, 6)})
        for x, y, t in ((5, 4, 7.5), (5, 5, 7.2), (6, 4, 7.2), (8, 6, 5.5), (8, 5, 5.8)):
            P(x, y, tone(PAPER, t))
    elif n == 4:                                                         # a lady who has turned away
        sky(DYE['brown'], 2.0, 4.5)
        rows(img, 3, 1, "...bbb..\n..bbbbb.\n..bbcbb.\n..bbcbb.\n...bbb..\n....s...\n...sss..\n..rsssr.\n.rrrsrrr\n.rrrrrrr\nrrrrrrrr", {'b': (B, 5), 'c': (B, 7), 's': (PAPER, 7), 'r': (DYE['cyan'], 5)})
    elif n == 5:                                                         # the cat
        sky(R, 2.5, 4.5)
        rows(img, 3, 2, "k.....k.\nkk...kk.\nkkkkkkk.\nkykkkyk.\nkkkpkkk.\n.kkkkk..\n..kkkkk.\n.kkkkkkk\n.kkkkkkk\n.kwkkwkk", {'k': (DYE['black'], 3), 'y': (Y, 8), 'p': (DYE['pink'], 7), 'w': (W, 7)})
        for x in range(14):
            P(x, 11, tone(BRASS, 5)) if x % 2 else None
    elif n == 6:                                                         # a corridor
        for y in range(12):
            for x in range(14):
                d = max(abs(x - 6.5) / 6.5, abs(y - 4.8) / 6.2)
                floor = (y - 4.8) / 6.2 >= abs(x - 6.5) / 6.5
                ceil_ = (4.8 - y) / 6.2 >= abs(x - 6.5) / 6.5
                P(x, y, tone(R, 1.5 + d * 4.0) if floor and abs(x - 6.5) < (y - 4) * 0.55 else tone(B, 1.0 + d * 4.5) if floor else tone(PLASTER, 2.0 + d * 4.0) if ceil_ else tone(DYE['green'], 1.5 + d * 4.0))
        for x, y in ((6, 4), (7, 4), (6, 5), (7, 5)):
            P(x, y, tone(Y, 9))
    elif n == 7:                                                         # a whale among clouds
        sky(DYE['light_blue'], 5.0, 9.0)
        rows(img, 1, 3, "....bbbbb...\n..bbbbbbbb.b\n.bbbbbbbbbbb\nbkbbbbbbbb.b\nwwwwwbbb....\n.wwww.......", {'b': (N, 5.5), 'k': (N, 1), 'w': (W, 8)})
        for x0, y0 in ((0, 9), (8, 10), (9, 1)):
            for x in range(x0, min(14, x0 + 6)):
                P(x, y0, tone(W, 9)); P(x, y0 + 1, tone(W, 7.5)) if y0 < 11 else None
    elif n == 8:                                                         # a moth
        sky(DYE['yellow'], 7.5, 6.0)
        rows(img, 1, 2, "bb...k.k..bb\nbbbb.k.k.bbbb\n.bbob.k.bobb.\n.bbbbbkbbbbb.\n..bbbbkbbbb..\n...cbbkbbc...\n...cc.k.cc...\n......k......".replace("bb...k.k..bb", "bb...k.k...bb")[:200], {'b': (B, 5.5), 'c': (B, 4), 'o': (R, 6), 'k': (B, 2)})
    elif n == 9:                                                         # stairs that go down into water
        sky(PLASTER, 4.5, 6.5)
        for k in range(6):
            for x in range(0, 13 - k * 2):
                P(x, 2 + k, tone(MARBLE, 8.0 - k * 0.5)); 
                if x == 12 - k * 2:
                    P(x, 2 + k, tone(MARBLE, 4.5))
        for y in range(8, 12):
            for x in range(14):
                P(x, y, tone(DYE['cyan'], 5.0 - (y - 8) * 0.8 + (1.5 if (x + y * 2) % 6 == 0 else 0.0)))
    elif n == 10:                                                        # a teapot and a key
        sky(DYE['brown'], 1.5, 3.5, 8)
        for y in range(8, 12):
            for x in range(14):
                P(x, y, tone(R, 5.0 - (y - 8) * 0.5))
        rows(img, 2, 3, "...b.....\n.wwwww...\nwwwwwwww.\nwwvwwvw.w\n.wwwwww..\n..www....", {'b': (BRASS, 7), 'w': (W, 8), 'v': (N, 6)})
        rows(img, 8, 9, ".b...\nbkbbb\n.b.b.", {'b': (BRASS, 7.5), 'k': (R, 3)})
    else:                                                                # a wood with one lit window in it
        sky(G, 1.0, 3.0)
        for k, x in enumerate((0, 2, 4, 9, 11, 13)):
            for y in range(12):
                P(x, y, tone(B, 1.5 + (k % 3) * 0.8))
        for y in range(9, 12):
            for x in range(14):
                P(x, y, tone(G, 3.5 - (y - 9) * 0.6 + ((x * 3 + y) % 5 == 0) * 1.0))
        rows(img, 6, 6, "yy\nyy", {'y': (Y, 8.5)}); P(5, 6, tone(B, 3)); P(8, 6, tone(B, 3)); P(6, 5, tone(B, 3)); P(7, 5, tone(B, 3)); P(6, 9, tone(Y, 5)); P(7, 9, tone(Y, 5))
    return img

def _picture(n):
    def f(name):
        p = Piece(name, 64, 191 + n)
        c = canvas(n)
        gilt = n % 3 != 1
        m = m_brass(6.0) if gilt else wood('mahogany', 4.5)
        p.box((1, 2, 15.4), (15, 14, 16), wood('mahogany', 3.0), skip=('south', 'east', 'west', 'up', 'down'), over={'north': lambda img, x, y, w, h: img.paste(c, (x, y))})
        p.box((0, 1, 15), (16, 2, 16), m, skip=('south',)); p.box((0, 14, 15), (16, 15, 16), m, skip=('south',)); p.box((0, 2, 15), (1, 14, 16), m, skip=('south', 'up', 'down')); p.box((15, 2, 15), (16, 14, 16), m, skip=('south', 'up', 'down'))
        return p
    return f
for _n in range(12):
    ALL[f'picture_{_n}'] = (_picture(_n), {}, False)

if __name__ == '__main__':
    for n in ALL:
        make(n, 'red' if ALL[n][2] else None)
    print(len(ALL), 'pieces')

# ================================================================================================ what turns
@piece('hand', hour={'k': 'hour'}, minute={'k': 'minute'}, second={'k': 'second'}, hour_small={'k': 'hour', 'small': True}, minute_small={'k': 'minute', 'small': True}, second_small={'k': 'second', 'small': True}, lift={'k': 'lift'})
def hand(name, k, small=False):
    """The hands of the clock on the wall and, two thirds as large, of the clock as tall as a man; and the hand of the dial over the lift: each points straight up, and is turned
    about the middle of its face (client)."""
    p = Piece(name, 16, 191)
    ink = m_flat(IRON, 2.0, 'ink'); red = m_flat(DYE['red'], 6.0, 'redhand')
    at = lambda q: (8 + (q[0] - 8) * 0.66, 8 + (q[1] - 8) * 0.66, 14.36 + (q[2] - 14.3) * 0.66) if small else q
    def box(lo, hi, mat):
        p.box(at(lo), at(hi), mat, skip=('south',))
    if k == 'hour':
        box((7.4, 7, 14.1), (8.6, 11, 14.35), ink); box((7, 10, 14.05), (9, 11, 14.3), ink); box((7.5, 11, 14.1), (8.5, 12, 14.35), ink)
    elif k == 'minute':
        box((7.6, 6.8, 13.9), (8.4, 13.4, 14.1), ink)
    elif k == 'second':
        box((7.8, 5.6, 13.75), (8.2, 13, 13.9), red); box((7.4, 7.4, 13.55), (8.6, 8.6, 13.75), brass)
    else:
        box((7.6, 4, 14.25), (8.4, 10.2, 14.45), red); box((7, 3.6, 14.1), (9, 5, 14.4), brass)
    return p

@piece('umbrella_open')
def umbrella_open(name):
    """The umbrella as it is held: a canopy of eight sides in steps, its stick, its crook of cane. The hand is about (8, 4, 8)."""
    p = Piece(name, 128, 211)
    r = DYE['blue']
    def silk(base):
        def f(img, x, y, w, h, side, seed):
            for j in range(h):
                for i in range(w):
                    if side in ('up', 'down'):
                        u, v = (i + 0.5) / w - 0.5, (j + 0.5) / h - 0.5
                        t = base + 1.0 - (u + v) * 1.4 if side == 'up' else base - 2.2 + (abs(u) + abs(v)) * 1.0
                    else:
                        t = base - 0.6 - (j / max(1, h)) * 0.8 + (0.4 if i % 5 == 0 else 0.0)
                    put(img, x + i, y + j, tone(r, round(t * 2) / 2))
        return Mat(f, ('silk', base))
    steps = [(11, 25.0, 1.0, 4.6), (9.5, 26.0, 1.0, 5.0), (7.5, 27.0, 1.0, 5.4), (5, 28.0, 1.0, 5.8), (2.5, 29.0, 1.0, 6.2)]
    for a, y, h, base in steps:
        b = round(a * 0.6 * 2) / 2
        m = silk(base)
        p.box((8 - b, y, 8 - a), (8 + b, y + h, 8 + a), m); p.box((8 - a, y, 8 - b), (8 - b, y + h, 8 + b), m, skip=('east',)); p.box((8 + b, y, 8 - b), (8 + a, y + h, 8 + b), m, skip=('west',))
    # a band of ribbon round the edge, the ferrule, the stick with its slide, the crook
    wine = m_smooth(DYE['red'], 6.0, 0.6, 0.0, 'band')
    a, b = 11, 6.5
    for q in (((8 - b, 24.4, 8 - a - 0.1), (8 + b, 25.0, 8 - a + 0.5)), ((8 - b, 24.4, 8 + a - 0.5), (8 + b, 25.0, 8 + a + 0.1)), ((8 - a - 0.1, 24.4, 8 - b), (8 - a + 0.5, 25.0, 8 + b)), ((8 + a - 0.5, 24.4, 8 - b), (8 + a + 0.1, 25.0, 8 + b))):
        p.box(*q, wine)
    p.box((7.5, 30, 7.5), (8.5, 32, 8.5), brass, skip=('down',))
    st = m_wood(tones('2c1608', '4f2c10', '784620', 'a06632', 'c28a4c', 'dcae74', 'f4d6a4', n=11), 5.0, name='cane')
    p.box((7.6, 1, 7.6), (8.4, 25, 8.4), st, skip=('up', 'down')); p.box((7.2, 20, 7.2), (8.8, 21.4, 8.8), brass)
    p.box((7.3, 0, 7.3), (8.7, 6, 8.7), st); p.box((7.3, -1.4, 7.3), (8.7, 0, 11.3), st); p.box((7.3, 0, 10), (8.7, 2, 11.3), st); p.box((7.2, 5.8, 7.2), (8.8, 6.6, 8.8), brass)
    return p

with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_pieces2.py'), encoding='utf-8') as _f:           # the floors from the twenty-first number on
    exec(compile(_f.read(), 'hotel_pieces2.py', 'exec'), {**globals(), '__name__': 'hotel_pieces2'})
with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_pieces3.py'), encoding='utf-8') as _f:           # the floors from the sixty-first number on
    _late = {**globals(), '__name__': 'hotel_pieces3'}
    exec(compile(_f.read(), 'hotel_pieces3.py', 'exec'), _late)
HIDE, STRAP, SEAM, BALL, NIGHT, hide_at = (_late[k] for k in ('HIDE', 'STRAP', 'SEAM', 'BALL', 'NIGHT', 'hide_at'))
