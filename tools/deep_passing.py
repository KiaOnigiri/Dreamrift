"""The one who goes by, made as the game would make it: a texel of its is a quarter of a block (SilenceRenderers.Passing draws it four times as large as it is told here). A long back of six links, each two or
three boxes, with a cornice and windows as a house has them; fins of a bone and a sheet, as the dragon has its wings; a sail of one sheet to a link.
    python3 tools/deep_passing.py              its geometry and its windows into PassingModel.java, its skin, its eye, the rooms behind the windows
    python3 tools/deep_passing.py look out.png"""
import math, os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from deep_plain import *
from deep_plain import _hash
from px import save

HIDE = T('16262f', '223a46', '304f5e', '3f6474', '527a89', '6b939d')
BELLY = T('4c5a5c', '62716f', '7b8a84', '96a398')
BONE = T('5a5140', '857a5e', 'b3a681', 'd8cda6')
WEED = T('1f4a3a', '2f6a4c')
MAW = T('0b1016', '1a1a22', '3a2228')
TOOTH = T('7a5630', 'b48d52', 'e0ca94', 'f8f0d6')
RUST = T('3a2620', '6a3d28', '95583a', '5a6066')
GOLD = T('b87a1c', 'f8c33a', 'ffe873')
NIGHT, FRAME = rgb('0a1016'), BONE

# the links of its back: how far it is to the next, half of how broad, from where to where it is high; what lies on it and under it (half as broad, and how high)
BACK = (('trunk', 30, 12, -6, 7, 9, -11, 9, 11), ('waist', 26, 11, -5, 6, 8, -10, 8, 9), ('loin', 23, 9, -4, 5, 6, -8, 6, 7), ('stem', 20, 7, -3, 4, 4, -6, 0, 0), ('stalk', 17, 4, -2, 3, 0, 0, 0, 0), ('whip', 12, 2, -2, 2, 0, 0, 0, 0))
# the windows in the side of each: how wide and how high, how high they begin, and where each of them does
PANES = ((4, 5, -2, (3, 10, 17, 24)), (3, 4, -2, (3, 9, 15, 21)), (2, 3, -1, (3, 8, 13, 18)), (2, 2, -1, (3, 8, 13, 17)), (1, 2, -1, (3, 7, 11, 15)), (1, 1, -1, (3, 6, 9)))
SAILS = (13, 10, 8, 6, 4, 3)
EYE = (11, -3, 22)
CHAINS = (8, 5)

m = Great('PassingModel', 256, 128)
m.note('the head: broad at the back and running out into a beak')
m.part('head', None, (0, -7, 0))
m.box('head', 'skull', (-11, -8, 16), (22, 10, 22))
m.box('head', 'crown', (-8, -11, 20), (16, 3, 18))
m.box('head', 'snout', (-7, -6, 0), (14, 7, 17))
m.note('scutes of bone along the middle of it')
for i, (y, z) in enumerate(((-7, 2), (-7, 9), (-12, 20), (-12, 28))):
    m.part('scute%d' % i, 'head', (0, y, z), (10, 0, 0)); m.box('scute%d' % i, 'scute' if not i else 'scute_%d' % i, (-2, 0, 0), (4, 2, 7), **({'like': 'scute'} if i else {}))
m.note('the eyes, as large as a man, and the lids that go over them; a brow of bone')
m.pair('lid', 'head', (10, -7, 22), (0, 0, 0), [('lid', (0, 0, -4), (2, 2, 8))])
m.pair('underlid', 'head', (10, 1, 22), (0, 0, 0), [('underlid', (0, -2, -4), (2, 2, 8))])
m.pair('brow', 'head', (9, -8, 16), (8, 4, 10), [('brow', (-1, -1, 0), (4, 2, 12))])
m.note('behind them the gills, and on each side a plate that opens and shuts over them')
m.pair('cover', 'head', (11, -3, 28), (0, 3, 0), [('cover', (0, -4, 0), (1, 8, 9))])
m.note('the lower jaw stands out beyond the upper one all round, and its teeth stand outside the lip')
m.part('jaw', 'head', (0, 2, 30))
m.box('jaw', 'gullet', (-11, 0, -14), (22, 6, 17))
m.box('jaw', 'chin', (-9, -1, -34), (18, 6, 20))
FANGS = ((-32, 6), (-28, 3), (-24, 5), (-20, 3), (-16, 4))
for i, (z, h) in enumerate(FANGS):
    m.pair('fang%d' % i, 'jaw', (8.5, -1, z), (0, 0, 6), [('fang%d' % h, (-0.5, -h, -0.5), (1, h + 1, 1))])
FORE = ((-5, 4), (-2, 6), (1, 3), (4, 5))
for i, (x, h) in enumerate(FORE):
    m.part('fore%d' % i, 'jaw', (x + 0.5, -1, -33.5), (6, 0, 0)); m.box('fore%d' % i, 'fang%d' % h if h not in {q for _, q in FANGS} | {q for _, q in FORE[:i]} else 'fore%d' % i, (-0.5, -h, -0.5), (1, h + 1, 1), **({'like': 'fang%d' % h} if h in {q for _, q in FANGS} | {q for _, q in FORE[:i]} else {}))
m.note('feelers at its chin, out to the sides and back along the jaw, with a light at the end of each')
for i, (x, y, z, roll, n) in enumerate(((6, 5, -32, -54, 11), (9, 5, -23, -46, 9))):
    m.pair('feeler%d' % i, 'jaw', (x, y, z), (53, 0, roll), [('feeler%d' % i, (-0.5, 0, -0.5), (1, n, 1))])
    m.pair('feelerb%d' % i, 'feeler%d' % i, (0, n, 0), (24, 0, 0), [('feelerb%d' % i, (-0.5, 0, -0.5), (1, n, 1))])
    m.pair('bud%d' % i, 'feelerb%d' % i, (0, n, 0), (0, 0, 0), [('bud', (-1, 0, -1), (2, 2, 2))])
m.note('its long back, link after link: a broad box, a narrower one on it, and the belly under it; and along the middle a sail, a sheet to a link')
z = 37
for i, (n, long, w, y0, y1, uw, uy, lw, ly) in enumerate(BACK):
    m.part(n, BACK[i - 1][0] if i else None, (0, 0 if i else -7, BACK[i - 1][1] if i else z))
    m.box(n, n, (-w, y0, 0), (2 * w, y1 - y0, long + 1))
    if uw:
        m.box(n, n + '_up', (-uw, uy, 0), (2 * uw, y0 - uy, long + 1))
    if lw:
        m.box(n, n + '_low', (-lw, y1, 0), (2 * lw, ly - y1, long + 1))
    m.part('sail_%d' % i, n, (0, uy if uw else y0, 1)); m.box('sail_%d' % i, 'sail_%d' % i, (0, -SAILS[i], 0), (0, SAILS[i] + 1, long))
m.note('a girdle of bone behind the head, which carries the great fins')
m.part('girdle', 'trunk'); m.box('girdle', 'girdle', (-13, -7, 0), (26, 15, 3)); m.box('girdle', 'collar', (-10, -12, 0), (20, 5, 3))
m.note('the great fins: a bone and a sheet behind it, and at the end of that another, with the fingers in it')
m.pair('arm', 'trunk', (12, -3, 8), (0, -24, 4), [('arm', (-1, -2, -2), (13, 3, 4)), ('armskin', (0, 0, 2), (12, 0, 9))])
m.pair('palm', 'arm', (12, 0, 0), (0, -6, 5), [('palm', (0, -1, -2), (18, 2, 2)), ('palmskin', (0, 0, 0), (18, 0, 16))])
m.note('the lesser ones, further back; two that stand up and hang down before the tail')
m.pair('leg', 'loin', (8, 2, 8), (0, -32, 24), [('leg', (0, -1, -2), (12, 2, 2)), ('legskin', (0, 0, 0), (12, 0, 9))])
m.part('lobe', 'stem', (0, -5, 7), (-20, 0, 0)); m.box('lobe', 'lobe', (0, -12, 0), (0, 13, 11))
m.part('dewlap', 'stem', (0, 4, 7), (20, 0, 0)); m.box('dewlap', 'dewlap', (0, -1, 0), (0, 13, 11))
m.note('and the tail: a fan above, a fan below, and between them a long thread with the last of its lights')
m.part('fan_top', 'whip', (0, 0, 11), (-20, 0, 0)); m.box('fan_top', 'fan_top', (0, -19, 0), (0, 20, 16))
m.part('fan_low', 'whip', (0, 0, 11), (20, 0, 0)); m.box('fan_low', 'fan_low', (0, -1, 0), (0, 17, 14))
m.part('thread', 'whip', (0, 0, 12)); m.box('thread', 'thread', (-0.5, -0.5, 0), (1, 1, 9))
m.part('threadb', 'thread', (0, 0, 9)); m.box('threadb', 'threadb', (-0.5, -0.5, 0), (1, 1, 9), like='thread')
m.part('lamp', 'threadb', (0, 0, 9)); m.box('lamp', 'lamp', (-1, -1, 0), (2, 2, 3))
m.note('it was moored once: a ring in the bone behind its cheek on either side, and what is left of the chains')
for s, (side, sg) in enumerate(SIDES):
    m.part('ring_' + side, 'trunk', (13 * sg, 4, 1.5), (0, 0, -7 * sg)); m.box('ring_' + side, 'ring_' + side, (-0.5 if sg > 0 else -0.5, 0, -1.5), (1, 3, 3), **({'like': 'ring_left'} if s else {}))
    for i in range(CHAINS[s]):
        flat = i % 2 == 0
        n = 'chain_%s_%d' % (side, i)
        m.part(n, 'chain_%s_%d' % (side, i - 1) if i else 'ring_' + side, (0, 3 if i else 2, 0), ((40, 28, 14, 6)[i] if i < 4 else 0, 0, 0))
        k = 'linkz' if flat else 'linkx'
        m.box(n, k if k not in m.at else '%s_%s' % (k, n), (-1.5, 0, 0) if flat else (0, 0, -1.5), (3, 4, 0) if flat else (0, 4, 3), **({'like': k} if k in m.at else {}))


def tooth(h):
    def f(t):
        if t.face in ('top', 'bottom'):
            return TOOTH[3 if t.face == 'top' else 0]
        return TOOTH[3 if t.fy < max(1, h - 3) else 2 if t.fy < h - 1 else 1 if t.fy < h else 0]
    return f


@m.body
def _(f, g, v):
    lit = rooms() if v else None
    hide = lambda n, b: mottled(n, HIDE, b, 0.17, 2)
    for n, b in (('skull', 3), ('crown', 4), ('snout', 3), ('gullet', 3), ('chin', 3), ('lid', 4), ('underlid', 3), ('cover', 4), ('arm', 4), ('palm', 4), ('leg', 4)):
        f.over(hide(n, b), [n])

    def weeds(t):
        # moss, in a few clumps, more of it above
        h = _hash(int(t.lx + 100) // 3, int(t.lz + t.ly) // 3, 41)
        return WEED[1 if (t.fx + t.fy) % 3 else 0] if h > (0.90 if t.face == 'top' else 0.95) else None

    def street(i):
        """The side of a link: under the eaves a cornice, then the wall with its windows, a sill under each, a plinth."""
        n, long, w, y0, y1, uw, uy, lw, ly = BACK[i]
        pw, ph, py, zs = PANES[i]

        def h(t):
            if t.face not in ('left', 'right'):
                return None
            y, z = int(math.floor(t.ly)), int(math.floor(t.lz))
            for q in zs:
                a, b = z - q, y - py
                if 0 <= a < pw and 0 <= b < ph:
                    # (lit only to be looked at here: in the game that is laid over it)
                    return lit.getpixel(((zs.index(q) * 5 + i * 3) % 8 * 4 + a, ROW[pw, ph] + b)) if lit else NIGHT
                if i < 5 and -1 <= a <= pw and -1 <= b <= ph and not (i > 2 and b != ph):
                    return BONE[2 if b == ph else 1 if b == -1 or a == -1 else 1]
            if y == y0:
                return BONE[2 if z % 4 else 1]
            if y == y0 + 1 and i < 4:
                return BONE[1] if z % 4 else HIDE[1]
            if y == y1 - 1:
                return HIDE[1]
            return None
        return h
    for i, (n, *_r) in enumerate(BACK):
        f.over(hide(n, 3), [n]); f.over(weeds, [n])
        f.over(street(i), [n])
        f.over(lambda t: BELLY[0] if t.face == 'bottom' else None, [n])
        if n + '_up' in f.geo:
            f.over(hide(n + '_up', 4), [n + '_up']); f.over(weeds, [n + '_up'])
        if n + '_low' in f.geo:
            f.over(lambda t: BELLY[{'bottom': 1}.get(t.face, 2 if t.fy % 2 == 0 else 1)], [n + '_low'])
    # the head: dark between the jaws, and under the plate of the gills
    f.over(weeds, ['crown', 'skull'])
    f.over(lambda t: MAW[1] if t.face == 'bottom' else HIDE[1] if t.face in ('left', 'right', 'front') and t.fy == t.fh - 1 else None, ['snout'])
    f.over(lambda t: MAW[0] if t.face == 'top' else HIDE[1] if t.fy == 0 else BELLY[1] if t.fy >= t.fh - 2 or t.face == 'bottom' else None, ['chin'])
    f.over(lambda t: MAW[0] if t.face == 'top' else BELLY[1] if t.fy >= t.fh - 2 or t.face == 'bottom' else None, ['gullet'])
    f.over(lambda t: MAW[1 + (int(t.lz) % 2)] if t.face in ('left', 'right') and 28 <= t.lz < 37 and -7 < t.ly < 1 else None, ['skull'])
    f.over(lambda t: HIDE[0] if t.face in ('left', 'right') and 17 <= t.lz < 27 and -8 < t.ly < 2 else None, ['skull'])
    f.over(lambda t: BONE[2] if t.face != 'bottom' and int(t.lz) == 0 else HIDE[2] if t.face in ('left', 'right') and int(t.lz) % 3 == 2 else None, ['cover'])
    f.over(card('.............. .............. ...dd....dd... .............. .............. .............. ..............'.split(), {'d': HIDE[0]}), ['snout'])
    f.over(lambda t: HIDE[1] if t.face == 'bottom' else HIDE[5] if t.face == 'top' else None, ['lid', 'underlid'])

    def bone(t):
        h = _hash(t.fx // 2, t.fy // 2, 77 + ord(t.face[0]))
        return BONE[max(0, min(3, 2 + (1 if t.face == 'top' or h > 0.85 else 0) - (1 if h < 0.25 or t.face == 'bottom' else 0)))]
    f.over(bone, ['scute', 'brow', 'girdle', 'collar', 'ring_left'])
    f.over(lambda t: BONE[1] if t.face in ('left', 'right') and t.fy % 5 == 4 else None, ['girdle'])
    f.over(lambda t: MAW[0] if t.face in ('left', 'right') and (t.fx, t.fy) == (1, 1) else RUST[2 if t.fy == 0 else 1], ['ring_left'])
    for h in {q for _, q in FANGS} | {q for _, q in FORE}:
        f.over(tooth(h), ['fang%d' % h])
    for i in range(2):
        for n in ('feeler%d' % i, 'feelerb%d' % i):
            f.over(lambda t: HIDE[2 if t.fy % 4 == 3 else 4], [n])
    f.over(lambda t: GOLD[2 if t.face in ('top', 'bottom') else 1 if t.fy == 0 else 2], ['bud']); f.over(lambda t: GOLD[2 if t.fx + t.fy else 1], ['lamp'])
    f.over(lambda t: HIDE[3 if t.fx % 3 else 2], ['thread'])

    # the sail: a ray to every six, leaning back
    skin = {'ray': BONE[1], 'bone': BONE[2], 'skin': HIDE[2], 'edge': HIDE[3]}
    for i in range(6):
        long, high = BACK[i][1], SAILS[i]; n = long // 6 + 1; step = (long - 2) / (n - 1)
        roots = [(int(round(k * step)), 0) for k in range(n)]
        tips = [(min(long - 1, r + high // 2 - (0 if high > 4 else 1)), high - int(round(0.2 * high * r / long)) - (k % 2 if high > 5 else 0)) for k, (r, _z) in enumerate(roots)]
        f.over(laid(webbed(roots, tips, 0.42), skin, lambda t: t.lz, lambda t: -t.ly), ['sail_%d' % i])
    # the fins: fingers in a skin
    skin = {'ray': HIDE[5], 'bone': BONE[1], 'skin': HIDE[2], 'edge': HIDE[3]}
    f.over(lambda t: 'clear' if t.lz > (9, 8, 7, 6, 6, 6, 7, 7, 8, 8, 9, 9)[t.fx] else HIDE[2 + (t.lz > (9, 8, 7, 6, 6, 6, 7, 7, 8, 8, 9, 9)[t.fx] - 1)], ['armskin'])
    f.over(laid(webbed((0, 0), ((17, 1), (16, 6), (13, 11), (8, 15), (2, 15)), 0.20), skin, lambda t: t.lx, lambda t: t.lz), ['palmskin'])
    f.over(laid(webbed((0, 0), ((11, 1), (10, 5), (6, 8), (1, 8)), 0.20), skin, lambda t: t.lx, lambda t: t.lz), ['legskin'])
    f.over(laid(webbed((0, 0), ((1, 18), (6, 17), (11, 14), (14, 9), (15, 3)), 0.20, 0), skin, lambda t: t.lz, lambda t: -t.ly), ['fan_top'])
    f.over(laid(webbed((0, 0), ((1, 15), (6, 14), (10, 11), (13, 7), (13, 2)), 0.20, 0), skin, lambda t: t.lz, lambda t: t.ly), ['fan_low'])
    f.over(laid(webbed((0, 0), ((1, 11), (5, 11), (9, 7), (10, 2)), 0.20, 0), skin, lambda t: t.lz, lambda t: -t.ly), ['lobe'])
    f.over(laid(webbed((0, 0), ((1, 11), (5, 11), (9, 7), (10, 2)), 0.20, 0), skin, lambda t: t.lz, lambda t: t.ly), ['dewlap'])
    for n in ('linkz', 'linkx'):
        f.over(lambda t: 'clear' if t.fx == 1 and t.fy in (1, 2) else RUST[3 if (t.fx + t.fy) % 3 == 0 else 2 if t.fy == 0 else 1], [n])


# ------------------------------------------------------------------ her eye, and who is still up
def eye():
    """The ball of its eye, eight by eight; the black of it, which goes over that; and in the black, very small, whoever it has noticed."""
    im = Image.new('RGBA', (16, 8)); inks = {'k': rgb('0a1016'), 'g': rgb('2c5a4c'), 'G': rgb('3f7a62'), 'a': rgb('a8621e'), 'A': rgb('e09a34'), 'w': rgb('fff3cc'), 'm': rgb('cfe4ea')}
    for x0, rows in ((0, '--kkkk-- -kgGGgk- kgaAAagk kGwAAAGk kGAAAAGk kgaAAagk -kgGGgk- --kkkk--'), (8, '-kk- kkkk kkkk -kk-'), (12, '-mm- mmmm -mm- m--m')):
        for y, r in enumerate(rows.split()):
            for x, c in enumerate(r):
                if c != '-':
                    im.putpixel((x0 + x, y), inks[c])
    save(im, 'entity/deep/passing_eye.png')
    return im


# eight rooms, as they are, and as they are when it has noticed one: whoever is in there has come up to the glass
ROOMS = {(4, 5): (('yYYy yyyy yyky kkkk kook', 'yyyy kkky WkWy kkky kkkk'), ('Yyyy yykk yykk kkkk okkk', 'yyyy ykkk yWkW ykkk kkkk'), ('cyyy cyyy ckyk ckkk ckkk', 'cyyy ckyk ckkk cWkW ckkk'), ('cygy cggg cygy cooy ooooo', 'cyyy ckkk cWkW ckkk ckkk'),
                  ('ykky kWYk kYkk ykky okko', 'kkky WkWy kkky kkkk kkkk'), ('yYYy kyyk kyyk kkkk oyyo', 'yyyy kkkk WkkW kkkk kkkk'), ('yyyy ykky kkkk ykky okko', 'ykkk yWkW ykkk kkkk kkkk'), ('oooo yyyy oooo yyyy oooo', 'oooo ykky kWWk ykky oooo')),
         (3, 4): (('YYy yyy yky kkk', 'yyy kkk WkW kkk'), ('yyk ykk ykk kkk', 'kkk WkW kkk kkk'), ('cyy cgg cgy coo', 'cyy ckk ckk ckk'), ('kYk yyy kkk oyo', 'kkk WkW kkk kkk'), ('YYy yyy yky kkk', 'yyy kkk WkW kkk'), ('kyy kky kky kkk', 'kkk WkW kkk kkk'), ('cyc cyc cyc cyc', 'ckc ckc ckc ckc'), ('ooo yyy ooo yyy', 'ooo WkW kkk ooo')),
         (2, 3): (('yy yk kk', 'kk kk kk'), ('yy ky kk', 'yk kk kk'), ('cy cy cy', 'ck ck ck'), ('yg gg oo', 'kk kk kk'), ('yy yy yy', 'yy kk kk'), ('yk yk kk', 'kk kk kk'), ('yy yy oo', 'ky kk kk'), ('oo yy oo', 'oo kk oo')),
         (2, 2): (('yy yy', 'kk kk'), ('yy yk', 'yk kk'), ('cy cy', 'ck ck'), ('yy oo', 'kk kk'), ('yy yy', 'yy kk'), ('yk yk', 'kk kk'), ('yy yy', 'ky kk'), ('oo yy', 'oo kk')),
         (1, 2): (('y y', 'k k'), ('y o', 'y k'), ('y y', 'k k'), ('y y', 'y k'), ('y o', 'k k'), ('y y', 'y k'), ('y y', 'k k'), ('o y', 'o k'))}
ROW = {(4, 5): 0, (3, 4): 10, (2, 3): 18, (2, 2): 24, (1, 2): 28, (1, 1): 28}


def rooms():
    im = Image.new('RGBA', (32, 32)); inks = {'y': rgb('f2bf66'), 'Y': rgb('ffe39c'), 'o': rgb('cf8c42'), 'k': rgb('2a1610'), 'c': rgb('8a4a34'), 'g': rgb('4f6b38'), 'W': rgb('fff6d8')}
    for (w, h), rows in ROOMS.items():
        for i, two in enumerate(rows):
            for k, r in enumerate(two):
                for y, line in enumerate(r.split()):
                    for x, c in enumerate(line[:w]):
                        im.putpixel((i * 4 + x, ROW[w, h] + k * h + y), inks[c])
    save(im, 'entity/deep/passing_windows.png')
    return im


def panes():
    """Where the windows are, for whoever lights them."""
    p = os.path.join(JAVA, 'PassingModel.java'); s = open(p, encoding='utf-8').read()
    a, b = s.index('    // ---- made by tools/deep_passing.py'), s.index('    // ---- end of what is made')
    rows = ['{%d, %d, %d, %d, %s}' % (w, h, ROW[w, h], y, ', '.join([str(BACK[i][2])] + [str(q) for q in zs])) for i, (w, h, y, zs) in enumerate(PANES)]
    new = '''    // ---- made by tools/deep_passing.py
    /** Where the eye is on the head: how far to the side, how high and how far back. */
    public static final float EYE_X = %d.0F, EYE_Y = %d.0F, EYE_Z = %d.0F;
    /** The links of its long back, one after another. */
    public static final String[] BACK = {%s};
    /** The windows in the side of each link: how wide and how high a pane is, in which row of the picture of the rooms it has its own, how high it begins, how far out the side of the link is, and then where along the link each begins. */
    public static final int[][] PANES = {%s};
''' % (*EYE, ', '.join('"%s"' % b[0] for b in BACK), ',\n        '.join(', '.join(rows[i:i + 3]) for i in range(0, 6, 3)))
    if s[a:b] != new:
        open(p, 'w', encoding='utf-8').write(s[:a] + new + s[b:])


def every():
    m.write(); panes(); m.save('passing'); eye(); rooms()


if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'look':
        ims = [m.look(None, ((-35, 14),), 6, variant=1), m.look(None, ((-90, 4),), 6, variant=1), m.look(None, ((0, 6), (150, 25)), 6, variant=1)]
        w = max(i.width for i in ims); o = Image.new('RGB', (w, sum(i.height for i in ims))); y = 0
        for i in ims:
            o.paste(i.convert('RGB'), (0, y)); y += i.height
        o.save(sys.argv[2]); print(o.size, m.w, m.h, sum(len(p['boxes']) for p in m.parts.values()), 'boxes')
    else:
        every()
