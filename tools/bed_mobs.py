"""«Under the bed»: whoever moves there. Each is told once, here: its parts, the boxes they are made of and what each box is made of. From that come both
the geometry the game builds (client/BedForms.java, written by this) and the skin it is drawn with, so the two cannot disagree.
    python3 tools/bed_mobs.py            all of it
    python3 tools/bed_mobs.py look out.png name ...   how they look, without the game"""
import sys, os, math, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import bed_form
from bed_form import *
from bed_form import _hash, _smooth
from px import rgb
from skin import Skin, cols, plain, cloth, fur, stone, soft, thread, plates, smoke, _hash, _smooth
from bed_tex import DYES, WOODS, METALS

HERE = os.path.dirname(os.path.abspath(__file__))
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'bed', 'client', 'BedForms.java')

# ================================================================== dust
# grey is never one grey: what lies under a bed is of wool, of paper, of skin and of soot
DUST = cols('57515f', '6c6673', '837d88', '9a949d', 'b0abb1', 'c6c2c4')
WARM, COOL = cols('5a5257', '706969', '887f7f', '9f9695', 'b5adaa', 'cbc4bf'), cols('525360', '676a76', '7e838e', '9599a1', 'acafb5', 'c3c5c9')
m = Model('dust', 128, 64)
m.part('body', None, (0, 24, 0))
# the lump itself: a flat front, for the face that comes with the dark, and behind it boxes turned against each other, so that no side of it is one plane and no corner stands above another
m.box('body', 'core', (-4, -7.8, -4), (8, 7, 5), DUST, lint(0.10), round=0.10)
m.part('ball', 'body', (0, 0, 1.3), (0, 45, 0))
m.box('ball', 'ball', (-3.5, -7.3, -3.5), (7, 6, 7), DUST, lint(0.10), light=-0.01, round=0.14)
m.part('belly', 'body', (0, 0, 0.9), (0, 20, 0))
m.box('belly', 'belly', (-5, -5.9, -2.8), (10, 4, 6), DUST, lint(0.10), light=-0.03, round=0.12)
m.part('crown', 'body', (-0.4, 0, 0.3), (0, 33, 0))
m.box('crown', 'crown', (-2.5, -9.0, -2.5), (5, 2, 5), DUST, lint(0.10), light=-0.02, round=0.06)
m.part('foot', 'body', (0, 0, 0.6), (0, 45, 0))
m.box('foot', 'foot', (-3, -1.5, -3), (6, 1, 6), DUST, lint(0.10), light=-0.16)
# two smaller lumps have rolled into it, and lie askew
m.part('lump_a', 'body', (3.5, -2.9, 2.0), (18, 34, 12))
m.box('lump_a', 'lump_a', (-2.5, -2, -2.5), (5, 4, 5), WARM, lint(0.10), light=0.0, round=0.16)
m.part('lump_b', 'body', (-3.0, -6.6, 1.8), (-14, 24, 24))
m.box('lump_b', 'lump_b', (-2, -2, -2), (4, 4, 4), COOL, lint(0.10), light=0.0, round=0.16)
# fluff that stands off it on every side, tuft beside tuft, each of two sheets set crosswise and lying a little aslant. What grows before the face is a part of its own: it is there while the lump lies, and
# parts when it opens its eyes
def tuft(k, name, on, at, to):
    # (a part is turned about z after x: so its sheet, which grows upward, comes to stand along `to`)
    far = math.sqrt(sum(c * c for c in to)); x, h, z = (c / far for c in to)
    m.part(name, on, at, (math.degrees(-math.asin(z)), 0, math.degrees(math.atan2(x, h))))
    for i, cross in enumerate((name, name + 'x')):
        if i:
            m.part(cross, name, (0, 0, 0), (0, 90, 0))
        sheet = 'fluff_%d' % ((k + i) % 3)
        if sheet in m.at:
            m.box(cross, cross, (-3.5, -4, 0), (7, 5, 0), like=sheet, mirror=(k + i) % 2 == 1)
        else:
            m.box(cross, sheet, (-3.5, -4, 0), (7, 5, 0), DUST, plain)


for k in range(30):
    h = 0.97 - 1.66 * (k + 0.5) / 30
    turn = k * 2.399963 + 0.4
    r = math.sqrt(1.0 - h * h)
    x, z = r * math.sin(turn), r * math.cos(turn)
    if z < -0.22 and abs(x) < 0.84 and -0.5 < h < 0.74:
        continue
    a = 6.2832 * _hash(k, 1, 71)
    tuft(k, 'tuft_%d' % k, 'body', (x * 3.7, -4.3 - h * 3.5, 0.7 + z * 3.9), (x + 0.55 * math.cos(a), h + 0.55 * math.sin(a), max(z, -0.2) + 0.25))
m.part('veil', 'body', (0, 0, 0))
for k, (x, y, dx, dy) in enumerate(((-2.4, -5.0, -0.8, 0.7), (0.2, -5.4, 0.15, 1.0), (2.6, -4.7, 0.9, 0.5), (-2.8, -2.8, -1.0, -0.2), (0.4, -3.6, -0.3, -0.8), (2.4, -2.6, 0.7, -0.6), (-0.9, -2.0, -0.2, -1.0))):
    tuft(k, 'veil_%d' % k, 'veil', (x, y, -3.8), (dx, dy, -0.62))
# two long hairs, and what else has been caught in it: a red thread that hangs out in a loop, a crumb
m.part('slant_a', 'body', (0, -6, 0), (8, 40, 0))
m.box('slant_a', 'haze_a', (-9, -6, 0), (18, 12, 0), DUST, plain, light=0.10)
m.part('thread', 'body', (3.4, -5.4, -4.4), (0, -48, 14))
m.box('thread', 'thread', (-1, -3, 0), (8, 6, 0), DUST, plain)
m.part('crumb', 'body', (1.3, -9.4, -1.0), (10, 26, -8))
m.box('crumb', 'crumb', (-1, -0.4, -1), (2, 1, 2), cols('7a4c22', '9c6630', 'c08a48', 'dcae6c'), plain, light=0.02)
m.part('ear_l', 'body', (2.2, -9.0, 0), (-10, 0, 16))
m.box('ear_l', 'ear', (-1.5, -8, -1), (3, 9, 2), DUST, lint(0.07), light=0.05)
m.box('ear_l', 'ear_haze', (-3.5, -11, 0), (7, 12, 0), DUST, plain, light=0.10)
m.part('ear_r', 'body', (-2.2, -9.0, 0), (-16, 0, -20))
m.box('ear_r', 'ear_', (-1.5, -8, -1), (3, 9, 2), like='ear', mirror=True)
m.box('ear_r', 'ear_haze_', (-3.5, -11, 0), (7, 12, 0), like='ear_haze', mirror=True)

SIDES = ('right', 'front', 'left', 'back', 'top', 'bottom')


@m.paint
def _(s, v):
    clear = (0, 0, 0, 0)

    def other(x, y, seed):
        q = _smooth(x, y, seed, 3.4)
        return WARM if q > 0.60 else COOL if q < 0.38 else DUST
    # the body: clumps of other greys, and no corners. (What looks up is not painted lighter: the game does that by itself)
    for n in ('core', 'ball', 'belly', 'crown', 'foot', 'lump_a', 'lump_b'):
        for k, f in enumerate(SIDES):
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    c = s.px[fx + x, fy + y]
                    if not c[3]:
                        continue
                    lum = (c[0] * 0.3 + c[1] * 0.59 + c[2] * 0.11 - 84) / 110.0
                    if f == 'top':
                        lum = 0.40 + (lum - 0.62) * 0.6
                    if n.startswith('lump'):
                        lum = max(0.30, lum)                               # (they lie askew: their undersides are seen)
                    s.px[fx + x, fy + y] = s.shade(other(x + k * 9, y + len(n) * 5, 41), lum, x, y)
                    if n != 'foot' and min(x, fw - 1 - x) + min(y, fh - 1 - y) < 1:
                        s.px[fx + x, fy + y] = clear
    # tufts: a few short hairs from one root, no two alike, lighter to the ends
    for n in ('fluff_0', 'fluff_1', 'fluff_2', 'haze_a', 'ear_haze'):
        ear, long, seed = n == 'ear_haze', n == 'haze_a', len(n) + ord(n[-1])
        for f in ('front', 'back'):
            fx, fy, fw, fh = s.faces(n)[f]
            keep = {}
            many = 14 if ear else 5 if long else 6
            for k in range(many):
                q, q2 = _hash(k, 3, seed), _hash(k, 8, seed)
                if ear or long:
                    a = 2 * math.pi * (k + 0.6 * q) / many
                    x, y = (fw - 1) / 2, (fh - 1) / 2 + (1.5 if ear else 0.5)
                    steps, bend = int((5.5 if ear else fw / 2) * (0.78 + 0.34 * q2)), 0.34 if ear else 0.46
                else:
                    a = -math.pi / 2 + (k - (many - 1) / 2) * 0.36 + (q - 0.5) * 0.24
                    x, y = (fw - 1) / 2 + (k - (many - 1) / 2) * 0.7, fh - 1.0
                    steps, bend = 1 + int(3.9 * q2 * (1.0 - abs(k - (many - 1) / 2) * 0.12)), 0.6
                for i in range(steps + 1):
                    if 0 <= int(round(x)) < fw and 0 <= int(round(y)) < fh:
                        # (not before the body itself: there one would see the sheet they are drawn on)
                        if not long or math.hypot(x - (fw - 1) / 2, (y - (fh - 1) / 2) * 1.2) > 4.8:
                            keep[(int(round(x)), int(round(y)))] = (k, 0.34 + 0.30 * i / max(1, steps))
                    a += (q - 0.5) * bend
                    x += math.cos(a); y += math.sin(a) * (fh / fw if long else 1.0)
            if not ear and not long:
                for x in range(1, fw - 1):
                    keep.setdefault((x, fh - 1), (x // 2 + ord(n[-1]), 0.36))
                    if 1 < x < fw - 2:
                        keep.setdefault((x, fh - 2), (x // 2 + ord(n[-1]), 0.42))
            for y in range(fh):
                for x in range(fw):
                    if (x, y) in keep:
                        k, lum = keep[(x, y)]
                        s.px[fx + x, fy + y] = s.shade((DUST, WARM, COOL, DUST)[k % 4], lum, x, y)
                    else:
                        s.px[fx + x, fy + y] = clear
    # somebody's hair, dark and long, over the crown and down behind
    for n, f, spots in (('ball', 'top', ((0, 5), (1, 4), (2, 4), (3, 3), (4, 2), (5, 2), (6, 1))), ('ball', 'left', ((1, 1), (2, 2), (2, 3), (3, 4))), ('belly', 'back', ((3, 0), (4, 1), (5, 1), (6, 2), (7, 2)))):
        for x, y in spots:
            s.put(n, f, x, y, rgb('5c4c50'))
    # the thread: a loop, and its end
    red = D('red')
    fx, fy, fw, fh = s.faces('thread')['front']
    bx = s.faces('thread')['back'][0]
    for y in range(fh):
        for x in range(fw):
            s.px[fx + x, fy + y] = clear; s.px[bx + x, fy + y] = clear
    for i, (x, y) in enumerate(((0, 1), (1, 1), (2, 1), (3, 2), (4, 3), (5, 3), (6, 2), (6, 1), (5, 0), (4, 1), (4, 2), (3, 4), (3, 5))):
        s.px[fx + x, fy + y] = red[2 + (i // 4) % 2]; s.px[bx + fw - 1 - x, fy + y] = red[2 + (i // 4) % 2]
    # and a shred of blue wool that has been felted in
    for x, y in ((3, 3), (4, 3), (4, 4), (5, 4), (6, 4)):
        s.put('ball', 'back', x, y, D('blue')[2 + (x + y) % 2])
    # where the face will be there is nothing by day but fluff that lies a little hollow
    for x, y in ((1, 3), (2, 3), (5, 3), (6, 3), (4, 5)):
        s.put('core', 'front', x, y, DUST[1])


def dust_face(sk):
    """The hollows its eyes shine from (what shines is on the layer that shines), and a small mouth: not there by day."""
    g = Skin(sk.w, sk.h); g.boxes = dict(sk.boxes)
    for x in (1, 5):
        g.rect('core', 'front', x, 2, 2, 3, cols('1c1822', '28222e'))
    for x, y in ((2, 6), (3, 5), (4, 5), (5, 6)):
        g.put('core', 'front', x, y, rgb('2e2834'))
    g.put('core', 'front', 3, 6, rgb('f0ece6')); g.put('core', 'front', 4, 6, rgb('d8d2cc'))
    return g


def dust_glow(sk):
    g = Skin(sk.w, sk.h); g.boxes = dict(sk.boxes)
    for x, ix in ((1, 2), (5, 5)):
        for dx in range(2):
            g.put('core', 'front', x + dx, 2, rgb('fff2c8')); g.put('core', 'front', x + dx, 3, rgb('ffd98a')); g.put('core', 'front', x + dx, 4, rgb('d99a50'))
        g.put('core', 'front', ix, 3, rgb('4a3020'))
    return g


m.glow = dust_glow
m.more = {'face': dust_face}

# ================================================================== the snake of socks: its head, one length of it, its tail; and what it is by day, a rolled-up pair
SOCKS = [('red', 'white'), ('blue', 'yellow'), ('purple', 'yellow'), ('green', 'white'), ('light_blue', 'white'), ('pink', 'red')]
m = Model('sock', 128, 64)
main = lambda v: D(SOCKS[v][0])
other = lambda v: D(SOCKS[v][1])
m.part('head', None, (0, 24, 0))
m.box('head', 'foot', (-6, -11, -13), (12, 9, 14), main, thread(2, 0.07))
m.box('head', 'heel', (-5, -13, -4), (10, 3, 7), other, thread(2, 0.07))
m.box('head', 'toe', (-5, -10, -16), (10, 7, 3), other, thread(2, 0.07), light=0.03)
m.part('jaw', 'head', (0, -3, -1), (6, 0, 0))
m.box('jaw', 'sole', (-5, -1, -13), (10, 3, 13), other, thread(2, 0.07), light=-0.04)
m.part('tongue', 'jaw', (0, 0, -12), (0, 0, 0))
m.box('tongue', 'ribbon', (-1, -0.5, -7), (2, 0, 8), D('red'), plain, light=0.1)
m.part('eye_l', 'head', (4.5, -11.5, -8), (-24, -18, 8))
m.box('eye_l', 'button_l', (-2, -4, -1), (4, 4, 1), D('black'), plain, light=0.06)
m.part('eye_r', 'head', (-4.5, -11.5, -8), (-24, 18, -8))
m.box('eye_r', 'button_r', (-2, -4, -1), (4, 4, 1), D('yellow'), plain, light=0.02)
m.part('length', None, (0, 24, 0))
m.box('length', 'leg', (-5.5, -10.5, -6), (11, 10, 12), main, thread(2, 0.07))
m.box('length', 'cuff', (-6, -11, 3), (12, 11, 4), other, cloth(1.6, 0.13), light=0.02)
m.part('tail', None, (0, 24, 0))
m.box('tail', 'end', (-4, -8, -5), (8, 7, 10), main, thread(2, 0.07))
m.box('tail', 'tip', (-3, -6, 4), (6, 5, 6), other, thread(2, 0.07))
# two socks thrown down one over the other: a cuff, a leg, a heel, a foot, a toe
m.part('pair', None, (0, 24, 0))
for k, (n, at, rot) in enumerate((('under', (-2, 0, 1), (0, 24, 0)), ('over', (-1, -3, -1), (2, -46, 3)))):
    q = '_' * k
    m.part(n, 'pair', at, rot)
    for b, pos, size, ramp, grain, light in (('shank', (-3, -3, -8), (6, 3, 9), main, thread(2, 0.07), 0.0), ('tread', (-3, -3, 1), (10, 3, 6), main, thread(2, 0.07), -0.02),
                                             ('welt', (-3.5, -3.6, -11), (7, 4, 3), other, cloth(1.6, 0.13), 0.02), ('heel_', (-4, -3.4, 4), (4, 3, 4), other, thread(2, 0.07), 0.0),
                                             ('nose', (6.4, -3.3, 1.5), (4, 3, 5), other, thread(2, 0.07), 0.03)):
        if k:
            m.box(n, b + q, pos, size, like=b)
        else:
            m.box(n, b, pos, size, ramp, grain, light=light)


def sock_pattern(s, name, v, faces=('right', 'front', 'left', 'back', 'top'), along=None):
    """along: 'z' or 'x', which way the sock lies; its stripes go round it"""
    a, b = D(SOCKS[v][0]), D(SOCKS[v][1])
    for f in faces:
        fx, fy, fw, fh = s.faces(name)[f]
        for y in range(fh):
            for x in range(fw):
                sx = s.strip_x(name, f, x) if f != 'top' else x
                hit = False
                ring = y
                if along == 'z':
                    ring = {'top': y, 'right': x, 'left': fw - 1 - x}.get(f, 0)
                    sx = {'top': x}.get(f, y)
                elif along == 'x':
                    ring = {'top': x, 'front': x, 'back': fw - 1 - x}.get(f, fh)
                    sx = {'top': y}.get(f, y)
                if v == 0:
                    hit = ring % 4 in (2, 3)
                elif v == 1:
                    q = ((sx + (3 if (y // 4) % 2 else 0)) % 6, y % 4)
                    hit = q in ((1, 1), (2, 1), (1, 2), (2, 2))
                elif v == 2:
                    q = (sx % 7, y % 6)
                    hit = q in ((3, 1), (2, 2), (3, 2), (4, 2), (3, 3))
                elif v == 3:
                    hit = (sx // 3 + y // 3) % 2 == 0
                elif v == 4:
                    hit = (ring + (0, 1, 2, 2, 1, 0)[sx % 6]) % 5 in (0, 1)
                else:
                    q = (sx % 6, y % 6)
                    hit = q in ((1, 1), (3, 1), (1, 2), (2, 2), (3, 2), (2, 3))
                if hit:
                    s.set(fx + x, fy + y, s._lit(name, f, x, y, b))


@m.paint
def _(s, v):
    for n in ('foot', 'leg', 'end', 'shank', 'tread'):
        sock_pattern(s, n, v, along={'shank': 'z', 'tread': 'x'}.get(n))
    # the welt is ribbed all round
    for f in ('right', 'front', 'left', 'back', 'top'):
        fx, fy, fw, fh = s.faces('welt')[f]
        for y in range(fh):
            for x in range(0, fw, 2):
                s.set(fx + x, fy + y, s._lit('welt', f, x, y, [D(SOCKS[v][1])[max(0, i - 1)] for i in range(len(D(SOCKS[v][1])))]))
    # the mouth: dark within, a seam along the toe
    for x in range(10):
        s.put('sole', 'top', x, 0, rgb('3a1820'))
    fx, fy, fw, fh = s.faces('sole')['top']
    for y in range(fh):
        for x in range(1, fw - 1):
            s.set(fx + x, fy + y, rgb('4a1c28') if (x + y) % 5 else rgb('5c2632'))
    for x in range(1, 9):
        s.put('toe', 'front', x, 3, D(SOCKS[v][1])[0 if x % 2 else 1])
    for x in range(0, 14, 2):
        for f in ('left', 'right'):
            s.put('foot', f, x, 8, D(SOCKS[v][0])[0])
    for n, holes in (('button_l', D('gray')), ('button_r', D('brown'))):
        for (x, y) in ((1, 1), (2, 2)):
            s.put(n, 'front', x, y, holes[0])
        s.put(n, 'front', 0, 0, holes[4]); s.put(n, 'front', 3, 3, holes[1])
        s.put(n, 'front', 0, 3, (0, 0, 0, 0)); s.put(n, 'front', 3, 0, (0, 0, 0, 0))


m.variants = 6

# ================================================================== the men of tin
TIN_FACE = cols('a8765a', 'c9977a', 'e6bb9c', 'f6d8bf')
def coat(v):
    return [cols('1c2c5c', '2c4484', '4262ac', '6484c8'), cols('5c2422', '78342e', '94483e', 'ae6656'), cols('1c2c5c', '2c4484', '4262ac', '6484c8')][v]
WHITE = cols('8e8a90', 'b4b0b2', 'd6d2cc', 'f0ece2')
BLACK = cols('121018', '1e1b26', '2e2a38', '464152')
GOLD = Mt('brass')
TINM = cols('4e5260', '727786', '989dab', 'bcc1cc', 'dfe3ea')


def tin_man(name, hat, peg=False):
    m = Model(name, 96, 96)
    m.part('body', None, (0, 10, 0))
    m.box('body', 'coat', (-4.5, -13, -3), (9, 13, 6), coat, soft(6, 0.06))
    m.box('body', 'tails', (-5, -1.5, -2.5), (10, 5, 6), coat, soft(6, 0.06), light=-0.05)
    m.box('body', 'collar', (-3, -14, -2.5), (6, 2, 5), (lambda v: GOLD if v == 2 else D('red') if v == 0 else D('gray')), plain)
    m.box('body', 'pack', (-3.5, -11.5, 3), (7, 8, 3), (lambda v: D('brown') if v == 0 else TINM if v == 1 else GOLD), soft(5, 0.08))
    for side, x in (('l', 4), ('r', -8)):
        m.box('body', 'pad_' + side, (x, -13.7, -3), (4, 2, 6), GOLD, plain, light=0.04, **({} if side == 'l' else {}))
    m.part('head', 'body', (0, -14, 0))
    m.box('head', 'face', (-3.5, -7, -3.5), (7, 7, 7), TIN_FACE, plain, edges=0.6)
    m.box('head', 'nose', (-0.5, -4, -4.5), (1, 2, 1), TIN_FACE, plain, light=0.06)
    if hat == 'shako':
        m.box('head', 'shako', (-4, -15, -4), (8, 9, 8), BLACK, soft(6, 0.05), light=0.03)
        m.box('head', 'crown', (-4.5, -16, -4.5), (9, 1, 9), BLACK, plain, light=0.08)
        m.box('head', 'peak', (-3.5, -7.2, -6), (7, 1, 3), BLACK, plain, light=0.05)
        m.part('plume', 'head', (0, -15.5, -3.5), (6, 0, 0))
        m.box('plume', 'feather', (-1, -6, -1), (2, 7, 2), (lambda v: D('red') if v == 0 else D('gray')), fur(2, 0.16))
    else:
        m.box('head', 'cap', (-4, -11, -3), (8, 5, 6), BLACK, soft(6, 0.05), light=0.0)
        m.part('flap_f', 'head', (0, -6.6, -4), (-7, 0, 0))
        m.box('flap_f', 'front', (-9, -8, -0.5), (18, 8, 1), BLACK, soft(6, 0.05), light=0.05)
        m.part('flap_b', 'head', (0, -6.6, 3.6), (7, 0, 0))
        m.box('flap_b', 'behind', (-9, -9, -0.5), (18, 9, 1), BLACK, soft(6, 0.05), light=0.02)
        m.part('plume', 'head', (0, -13.5, -4.5), (0, 0, 0))
        m.box('plume', 'feather', (-1.5, -4, -1.5), (3, 6, 3), D('red'), fur(2, 0.12))
    for side, x, s in (('l', 6.0, 1), ('r', -6.0, -1)):
        m.part('arm_' + side, 'body', (x, -11.5, 0))
        if side == 'l':
            m.box('arm_l', 'sleeve', (-1.5, -1.5, -2), (3, 10, 4), coat, soft(6, 0.06))
            m.box('arm_l', 'hand', (-1.5, 8, -2), (3, 3, 4), WHITE, plain, grow=-0.1)
        else:
            m.box('arm_r', 'sleeve_', (-1.5, -1.5, -2), (3, 10, 4), like='sleeve', mirror=True)
            m.box('arm_r', 'hand_', (-1.5, 8, -2), (3, 3, 4), like='hand', mirror=True, grow=-0.1)
    m.part('leg_l', None, (2.4, 10, 0))
    m.box('leg_l', 'trouser', (-2, 0, -2), (4, 11, 4), WHITE, plain)
    m.box('leg_l', 'boot', (-2, 10, -3), (4, 4, 5), BLACK, plain, light=0.04, grow=0.15)
    m.part('leg_r', None, (-2.4, 10, 0))
    if peg:
        m.box('leg_r', 'stump', (-2, 0, -2), (4, 5, 4), like='trouser')
        m.box('leg_r', 'peg', (-1, 5, -1), (2, 9, 2), Wd('walnut'), plain)
    else:
        m.box('leg_r', 'trouser_', (-2, 0, -2), (4, 11, 4), like='trouser', mirror=True)
        m.box('leg_r', 'boot_', (-2, 10, -3), (4, 4, 5), like='boot', mirror=True, grow=0.15)
    if hat == 'shako':
        # the rifle, in the right hand; the bayonet on it
        m.part('rifle', 'arm_r', (0, 9.5, 0))
        m.box('rifle', 'stock', (-1, -2, 1), (2, 4, 9), Wd('walnut'), plain)
        m.box('rifle', 'barrel', (-0.5, -1.5, -17), (1, 2, 18), TINM, plain)
        m.box('rifle', 'blade', (-0.5, -1, -26), (1, 1, 9), TINM, plain, light=0.16)
        m.part('key', 'body', (0, -7, 6), (0, 0, 0))
        m.box('key', 'shaft', (-0.5, -0.5, 0), (1, 1, 5), TINM, plain)
        m.box('key', 'bow', (-3, -1.5, 4.5), (6, 3, 1), (lambda v: GOLD if v == 0 else TINM), plain, light=0.05)
        # the spring that has come out of the back of one who is broken
        m.part('spring', 'body', (1.5, -8, 5.5), (-20, 25, 0))
        for k in range(4):
            m.box('spring', f'coil{k}', (-2 + (k % 2) * 0.6, -2 + (k % 2) * 0.5, k * 2), (4, 4, 1), TINM, plain, light=0.06, **({} if k == 0 else {}))
    else:
        m.part('sabre', 'arm_l', (1, 8.5, -0.5), (20, 0, 0))
        m.box('sabre', 'grip', (-1, -1.5, -1), (2, 3, 2), GOLD, plain)
        m.box('sabre', 'steel', (-0.5, 1, -1), (1, 14, 2), TINM, plain, light=0.12)
    return m


def tin_paint(s, v, hat):
    eye, cheek = rgb('1e1a28'), rgb('e08a7c')
    for x in (1, 5):
        s.put('face', 'front', x, 2, eye); s.put('face', 'front', x, 3, eye)
        s.put('face', 'front', x, 1, rgb('6a4a38'))
    s.put('face', 'front', 0, 4, cheek); s.put('face', 'front', 6, 4, cheek)
    if hat != 'shako':
        # a moustache one could hang a coat on
        for x, y in ((0, 5), (1, 5), (2, 4), (3, 4), (4, 4), (5, 5), (6, 5), (0, 4), (6, 4)):
            s.put('face', 'front', x, y, rgb('d8d4cc') if (x, y) not in ((2, 4), (4, 4)) else rgb('b8b4ae'))
    else:
        for x in (2, 3, 4):
            s.put('face', 'front', x, 5, rgb('8a4a3a'))
    # belts crossed on the breast, a plate where they meet
    for y in range(11):
        a = y * 7.0 / 10
        for x in (int(a), 8 - int(a)):
            for f in ('front', 'back'):
                s.rect('coat', f, x, y, 1, 1, WHITE, 0.02)
    s.rect('coat', 'front', 3, 4, 3, 3, GOLD, 0.05)
    s.rect('coat', 'front', 4, 5, 1, 1, GOLD, 0.25)
    s.band('coat', 11, 1, WHITE)
    s.rect('coat', 'front', 4, 11, 1, 1, GOLD, 0.1)
    s.band('tails', 4, 1, D('red') if v != 1 else TINM)
    s.band('sleeve', 8, 2, D('red') if v == 0 else TINM if v == 1 else GOLD)
    for y in range(11):
        s.rect('trouser', 'left', 1, y, 1, 1, D('red') if v != 1 else D('gray'))
    if hat == 'shako':
        s.band('shako', 7, 1, GOLD)
        s.rect('shako', 'front', 2, 2, 4, 4, GOLD, 0.04)
        s.rect('shako', 'front', 3, 3, 2, 2, GOLD, 0.2)
        for x, y in ((0, 1), (1, 2), (6, 2), (7, 1)):
            s.rect('shako', 'front', x, y, 1, 1, WHITE)
    else:
        # the hat is a half-moon worn across: the corners cut away, a gold edge along the curve, a cockade
        for n, h in (('front', 8), ('behind', 9)):
            for f in ('front', 'back'):
                fx, fy, fw, fh = s.faces(n)[f]
                for x in range(fw):
                    q = abs(x - (fw - 1) / 2) / (fw / 2)
                    top = int(round((h - 2.4) * q ** 2.6))
                    for y in range(fh):
                        if y < top:
                            s.px[fx + x, fy + y] = (0, 0, 0, 0)
                        elif y == top:
                            s.rect(n, f, x, y, 1, 1, GOLD, 0.05)
            for f in ('top',):
                fx, fy, fw, fh = s.faces(n)[f]
                for x in range(fw):
                    q = abs(x - (fw - 1) / 2) / (fw / 2)
                    s.px[fx + x, fy] = GOLD[2] if int(round((h - 2.4) * q ** 2.6)) == 0 else (0, 0, 0, 0)
            for f in ('left', 'right'):
                fx, fy, fw, fh = s.faces(n)[f]
                for y in range(h - 3):
                    s.px[fx, fy + y] = (0, 0, 0, 0)
        s.rect('front', 'front', 8, 3, 2, 3, D('red'), 0.04); s.rect('front', 'front', 7, 4, 4, 1, D('red'), 0.0); s.rect('front', 'front', 8, 4, 2, 1, D('white'), 0.0)
    for y in range(8):
        for x in range(1, 6):
            if y in (2, 5):
                s.tone('pack', 'back', x, y, -0.18)
    if v == 1:
        # his paint has come off; what is under it is grey, and here and there rust
        rust = cols('5a2c18', '7c4222', 'a05c30', 'b87848')
        for n in ('coat', 'tails', 'sleeve', 'trouser', 'face', 'shako', 'crown'):
            for f, x, y, sx in list(s.each(n)):
                q = _smooth(sx, y, 77 + len(n), 4.2)
                if q > (0.74 if n != 'face' else 0.86):
                    s.rect(n, f, x, y, 1, 1, TINM, 0.0)
                elif q < 0.12:
                    s.rect(n, f, x, y, 1, 1, rust, 0.0)
        # and a crack goes down his face, through one eye
        for x, y in ((5, 0), (5, 1), (4, 2), (5, 4), (4, 5), (4, 6)):
            s.put('face', 'front', x, y, rgb('2a2028'))
        s.put('face', 'front', 5, 2, rgb('0c0a10')); s.put('face', 'front', 5, 3, rgb('0c0a10'))


m = tin_man('tin', 'shako')
m.paint(lambda s, v: tin_paint(s, v, 'shako'))
m.variants = 2


def tin_glow(sk):
    g = Skin(sk.w, sk.h); g.boxes = dict(sk.boxes)
    for x in (1, 5):
        g.put('face', 'front', x, 2, rgb('ffb080')); g.put('face', 'front', x, 3, rgb('f06a40'))
    return g


m.glow = tin_glow
m = tin_man('captain', 'bicorne', True)
m.paint(lambda s, v: tin_paint(s, 2, 'bicorne'))

# ================================================================== the soldier as he goes with one at home: a toy, thirteen pixels from his boots to his plume, and each of them as large as anybody's
m = Model('tinling', 64, 32)
C_ = {k: rgb(v) for k, v in {'blue': '2f57a5', 'light': '4a76c4', 'dark': '24427f', 'gold': 'e0b040', 'white': 'ece8de', 'shade': 'c2beb4', 'red': 'b8303a', 'black': '1c1a24', 'grey': '34323e', 'skin': 'd2a07e', 'cheek': 'e08a7c', 'eye': '1e1a28',
                             'steel': 'b4bcc8', 'bright': 'dfe5ee', 'wood': '6a4428', 'hide': '7a4e2c'}.items()}
m.part('body', None, (0, 21, 0))
m.box('body', 'coat', (-1.5, -3, -1), (3, 3, 2), [C_['blue']], plain)
m.box('body', 'pack', (-1, -3, 1), (2, 2, 1), [C_['hide']], plain)
m.part('head', 'body', (0, -3, 0))
m.box('head', 'face', (-1.5, -3, -1.5), (3, 3, 3), [C_['skin']], plain)
m.box('head', 'shako', (-1.5, -6, -1.5), (3, 3, 3), [C_['black']], plain, grow=0.25)
m.part('plume', 'head', (0, -6, -1.5))
m.box('plume', 'feather', (-0.5, -2, 0), (1, 2, 1), [C_['red']], plain)
for side, s_ in (('l', 1), ('r', -1)):
    m.part('arm_' + side, 'body', (2 * s_, -2.5, 0))
    m.box('arm_' + side, 'sleeve' + ('' if s_ > 0 else '_'), (-0.5, -0.5, -1), (1, 4, 2), [C_['blue']], plain, **({} if s_ > 0 else {'like': 'sleeve', 'mirror': True}))
    m.part('leg_' + side, None, (s_, 21, 0))
    m.box('leg_' + side, 'leg' + ('' if s_ > 0 else '_'), (-0.5, 0, -1), (1, 3, 2), [C_['white']], plain, **({} if s_ > 0 else {'like': 'leg', 'mirror': True}))
m.part('rifle', 'arm_r', (0, 3, 0))
m.box('rifle', 'stock', (-0.5, -0.5, 0), (1, 1, 3), [C_['wood']], plain)
m.box('rifle', 'barrel', (-0.5, -0.5, -6), (1, 1, 6), [C_['steel']], plain)
m.part('key', 'body', (0, -2, 2))
m.box('key', 'bow', (-1.5, -0.5, 0), (3, 1, 1), [C_['gold']], plain)
m.part('spring', 'body')


@m.paint
def _(s, v):
    rows = {'coat': ('lwl', 'wgw', 'bgb'), 'face': ('sss', 'ese', 'crc'), 'shako': ('kkk', 'kgk', 'ggg'), 'sleeve': 'gblw', 'leg': 'wwk', 'pack': 'hh', 'feather': 'rr'}
    ink = {'l': 'light', 'b': 'blue', 'w': 'white', 'g': 'gold', 's': 'skin', 'e': 'eye', 'c': 'cheek', 'r': 'red', 'k': 'black', 'h': 'hide'}
    for name, r in rows.items():
        for face, (_, _, fw, fh) in s.faces(name).items():
            for y in range(fh):
                for x in range(fw):
                    if face in ('top', 'bottom'):
                        c = {'coat': 'dark', 'face': 'skin', 'shako': 'grey' if face == 'top' else 'black', 'sleeve': 'gold' if face == 'top' else 'white', 'leg': 'white' if face == 'top' else 'black', 'pack': 'hide', 'feather': 'red'}[name]
                    elif name == 'coat':
                        c = ink[r[y][x]] if face == 'front' else 'blue' if y < 2 else 'dark'
                    elif name == 'face':
                        c = ink[r[y][x]] if face == 'front' else 'skin'
                    elif name == 'shako':
                        c = ink[r[y][x]] if face == 'front' else 'gold' if y == 2 else 'black'
                    else:
                        c = ink[r[y]]
                        if c == 'white' and name == 'leg' and face == 'back':
                            c = 'shade'
                    s.put(name, face, x, y, C_[c])
    s.put('face', 'front', 1, 2, rgb('8a4a3a'))
    for face, (_, _, fw, fh) in s.faces('barrel').items():                               # it is bright along the edge, and brightest at the point
        for y in range(fh):
            for x in range(fw):
                s.put('barrel', face, x, y, C_['bright' if face in ('top', 'front') else 'steel'])


# ================================================================== the bear
FUR = cols('7a4a2a', '946038', 'ae7a4a', 'c4935e', 'd8ae7c', 'eacaa2')
PALE = cols('b08c62', 'ceae84', 'e6caa2', 'f4e2c4', 'fcf2dc')
m = Model('bear', 160, 96)
m.part('body', None, (0, 24, 0))
m.box('body', 'trunk', (-8, -17, -6), (16, 17, 12), FUR, plush(), round=0.12)
m.box('body', 'hips', (-9, -8, -6.5), (18, 8, 13), FUR, plush(), round=0.08)
m.box('body', 'belly', (-5.5, -15, -7.2), (11, 13, 2), PALE, plush(), round=0.06)
m.part('head', 'body', (0, -16, -0.5))
m.box('head', 'skull', (-10, -15, -7.5), (20, 15, 15), FUR, plush(), light=0.03, round=0.12)
m.box('head', 'snout', (-4.5, -7, -11), (9, 6, 5), PALE, plush(), round=0.05)
m.box('head', 'nose', (-2, -7.8, -12), (4, 3, 2), D('black'), plain, light=0.05)
for side, x in (('l', 5.5), ('r', -11.5)):
    m.box('head', 'ear_' + side, (x, -19.5, -2), (6, 7, 4), FUR, plush(), light=0.02, **({} if side == 'l' else {}))
for side, x, z in (('l', 8.5, -14), ('r', -8.5, 14)):
    m.part('arm_' + side, 'body', (x, -14.5, -1), (-38, 0, z))
    if side == 'l':
        m.box('arm_l', 'arm', (-1.5, -2, -3.5), (6, 13, 7), FUR, plush(), light=-0.02, round=0.08)
        m.box('arm_l', 'paw', (-1, 10, -3), (5, 2, 6), PALE, plush())
    else:
        m.box('arm_r', 'arm_', (-4.5, -2, -3.5), (6, 13, 7), like='arm', mirror=True)
        m.box('arm_r', 'paw_', (-4, 10, -3), (5, 2, 6), like='paw', mirror=True)
for side, x, y in (('l', 6, -16), ('r', -6, 16)):
    m.part('leg_' + side, 'body', (x, -4, -4), (0, y, 0))
    if side == 'l':
        m.box('leg_l', 'leg', (-3.5, -4, -12), (7, 8, 12), FUR, plush(), light=-0.02, round=0.08)
        m.box('leg_l', 'sole', (-3, -3.5, -13), (6, 7, 2), PALE, plush(), light=0.04)
    else:
        m.box('leg_r', 'leg_', (-3.5, -4, -12), (7, 8, 12), like='leg', mirror=True)
        m.box('leg_r', 'sole_', (-3, -3.5, -13), (6, 7, 2), like='sole', mirror=True)
m.box('body', 'band', (-8.6, -17.6, -6.6), (17, 3, 13), D('blue'), cloth(3, 0.07))
m.part('bow', 'body', (0, -15.5, -8), (0, 0, 0))
m.box('bow', 'knot', (-1.5, -1.5, -1.5), (3, 3, 2), D('blue'), plain, light=0.06)
m.part('wing_l', 'bow', (1, 0, 0), (0, -10, -8))
m.box('wing_l', 'wing', (0, -2.5, -1), (6, 5, 1), D('blue'), cloth(2.4, 0.12), light=0.04)
m.part('wing_r', 'bow', (-1, 0, 0), (0, 10, 8))
m.box('wing_r', 'wing_', (-6, -2.5, -1), (6, 5, 1), like='wing', mirror=True)


@m.paint
def _(s, v):
    # eyes: one of black glass, one a button sewn on later, with a cross of thread; brows give him his kindness
    for a in range(3):
        for b in range(3):
            if (a, b) not in ((0, 0), (2, 0), (0, 2), (2, 2)):
                s.put('skull', 'front', 3 + a, 6 + b, rgb('1a1420'))
    for (a, b) in ((0, 0), (2, 0), (0, 2), (2, 2)):
        s.put('skull', 'front', 3 + a, 6 + b, rgb('3a2a2a'))
    s.put('skull', 'front', 3, 6, rgb('f6f2fa')); s.put('skull', 'front', 4, 6, rgb('4a4050'))
    br = D('brown')
    for a in range(4):
        for b in range(4):
            if (a in (0, 3)) and (b in (0, 3)):
                continue
            s.put('skull', 'front', 14 + a, 5 + b, br[1] if a == 3 or b == 3 else br[3] if a == 0 or b == 0 else br[2])
    for (x, y) in ((15, 6), (16, 7)):
        s.put('skull', 'front', x, y, br[0])
    for (x, y) in ((16, 6), (15, 7)):
        s.put('skull', 'front', x, y, D('white')[3])
    for x in (3, 4, 5):
        s.tone('skull', 'front', x, 4, -0.16); s.tone('skull', 'front', x + 11, 3, -0.16)
    dk = rgb('5a3622')
    for (x, y) in ((4, 2), (4, 3), (3, 4), (2, 4), (5, 4), (6, 4), (1, 3), (7, 3)):
        s.put('snout', 'front', x, y, dk)
    # a cheek worn pink by many nights
    for x in (2, 17):
        s.rect('skull', 'front', x, 10, 2, 2, cols('c07a58', 'd08c68', 'dc9c78'), 0.0)
    p = D('red')
    for y in range(5):
        for x in range(6):
            s.rect('hips', 'left', 4 + x, 2 + y, 1, 1, p if (x // 2 + y // 2) % 2 else D('white'))
    for i in range(0, 7, 2):
        for (x, y) in ((3 + i, 1), (3 + i, 7), (3, 1 + i), (10, 1 + i)):
            if y < 8:
                s.put('hips', 'left', x, y, rgb('4a3428'))
    for n, f in (('sole', 'front'), ('paw', 'bottom')):
        fx, fy, fw, fh = s.faces(n)[f]
        for (x, y) in ((fw // 2 - 1, fh // 2), (fw // 2, fh // 2), (fw // 2 - 1, fh // 2 + 1), (fw // 2, fh // 2 + 1)):
            s.rect(n, f, x, y, 1, 1, cols('b08058', 'c49468'), 0.0)
        for x in (1, fw - 2):
            s.rect(n, f, x, 1, 1, 1, cols('b08058', 'c49468'), 0.0)
        s.rect(n, f, fw // 2 - 1, 1, 2, 1, cols('b08058', 'c49468'), 0.0)
    for y in range(1, 12):
        if y % 2 == 0:
            s.tone('belly', 'front', 5, y, -0.20)
    for n in ('ear_l', 'ear_r'):
        s.rect(n, 'front', 1, 1, 4, 4, PALE, -0.04)
        for f in ('front', 'back'):
            fx, fy, fw, fh = s.faces(n)[f]
            for (x, y) in ((0, 0), (fw - 1, 0)):
                s.px[fx + x, fy + y] = (0, 0, 0, 0)


# ================================================================== the clockwork car
m = Model('car', 160, 96)
RED = cols('6a1a20', '8f2a2a', 'b83e38', 'd65c4a', 'ec8468')
m.part('body', None, (0, 24, 0))
m.box('body', 'floor', (-12, -7, -25), (24, 3, 48), RED, plain)
m.box('body', 'bonnet', (-11, -14, -24), (22, 8, 16), RED, plain, light=0.03)
m.box('body', 'nose', (-9, -12, -27), (18, 7, 3), TINM, plain)
m.box('body', 'side_l', (9, -14, -9), (3, 8, 24), RED, plain)
m.box('body', 'side_r', (-12, -14, -9), (3, 8, 24), RED, plain)
m.box('body', 'back', (-11, -15, 14), (22, 9, 9), RED, plain, light=0.02)
m.box('body', 'seat', (-9, -9, 0), (18, 3, 6), D('brown'), soft(4, 0.08))
m.box('body', 'rest', (-9, -15, 5), (18, 7, 2), D('brown'), soft(4, 0.08))
m.box('body', 'seat2', (-9, -9, 9), (18, 3, 6), like='seat')
m.box('body', 'dash', (-9, -13.5, -9), (18, 6, 1), Wd('walnut'), plain)
for side, x in (('l', 7), ('r', -11)):
    m.box('body', 'lamp_' + side, (x, -15.5, -26), (4, 4, 3), GOLD, plain, light=0.04, **({} if side == 'l' else {}))
m.box('body', 'bumper', (-13, -6, -29), (26, 2, 2), TINM, plain, light=0.06)
m.box('body', 'bumper2', (-13, -6, 24), (26, 2, 2), like='bumper')
m.part('pane', 'body', (0, -13.5, -8.5), (-18, 0, 0))
m.box('pane', 'glass', (-9, -8, 0), (18, 8, 0), cols('8ab4cc', 'b4d4e2', 'd8ecf2'), plain)
m.part('wheel', None, (0, 0, 0))
wheel(m, 'wheel', 'tyre', 5, 4, BLACK, light=0.03)
wheel(m, 'wheel', 'hub', 2, 5, TINM, light=0.05)
m.part('steer', 'body', (-4.5, -11, -6.5), (-32, 0, 0))
m.box('steer', 'rim', (-3, -3, -0.5), (6, 6, 1), BLACK, plain, light=0.05)
m.part('key', None, (0, 12, 23))
m.box('key', 'shaft', (-1, -1, 0), (2, 2, 6), GOLD, plain)
m.box('key', 'bow', (-5, -3, 5.5), (10, 6, 1), GOLD, plain, light=0.05)


@m.paint
def _(s, v):
    w = D('white')
    # a white stripe from end to end, a number on each side, a grille, a row of rivets
    for n, f in (('bonnet', 'top'), ('back', 'top'), ('back', 'back'), ('bonnet', 'front')):
        fx, fy, fw, fh = s.faces(n)[f]
        s.rect(n, f, fw // 2 - 3, 0, 2, fh, w); s.rect(n, f, fw // 2 + 1, 0, 2, fh, w)
    for y in range(1, 6):
        for x in range(1, 17):
            s.put('nose', 'front', x, y, rgb('2a2832') if x % 2 else s.get('nose', 'front', x, y))
    for n, f in (('side_l', 'left'), ('side_r', 'right')):
        # a white round with the number seven in it
        for y in range(8):
            for x in range(9):
                if (x in (0, 8)) and (y in (0, 1, 6, 7)) or (x in (1, 7)) and y in (0, 7):
                    continue
                s.rect(n, f, 7 + x, y, 1, 1, w)
        for (x, y) in ((3, 2), (4, 2), (5, 2), (5, 3), (4, 4), (4, 5), (4, 6)):
            s.put(n, f, 7 + x, y, rgb('26242e'))
    for x in range(1, 47, 5):
        s.rect('floor', 'left', x, 1, 1, 1, GOLD, 0.1); s.rect('floor', 'right', x, 1, 1, 1, GOLD, 0.1)
    for n in ('lamp_l', 'lamp_r'):
        s.rect(n, 'front', 1, 1, 2, 2, cols('ffe9a8', 'fff6d8'))
    fx, fy, fw, fh = s.faces('glass')['front']
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('glass')[f]
        for y in range(fh):
            for x in range(fw):
                rim = x in (0, fw - 1) or y == 0
                s.px[fx + x, fy + y] = TINM[3] if rim else rgb('d8ecf2', 70 if (x + y) % 9 > 1 else 130)
    on_wheel(s, 'tyre', 5, lambda q, a, x, y: (w[3 if q < 2.6 else 2] if q < 3.3 else BLACK[2] if q > 4.3 else None))
    on_wheel(s, 'hub', 2, lambda q, a, x, y: TINM[1] if q > 1.0 and (a % 90 < 12 or a % 90 > 78) else None)
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('rim')[f]
        for y in range(6):
            for x in range(6):
                q = math.hypot(x - 2.5, y - 2.5)
                if q > 3.3 or 1.2 < q < 2.2 and x not in (2, 3):
                    s.px[fx + x, fy + y] = (0, 0, 0, 0)
        fx, fy, fw, fh = s.faces('bow')[f]
        for (x, y) in ((2, 2), (2, 3), (3, 2), (3, 3), (6, 2), (6, 3), (7, 2), (7, 3), (0, 0), (0, 5), (9, 0), (9, 5)):
            s.px[fx + x, fy + y] = (0, 0, 0, 0)


# ================================================================== the train: the engine and what it draws
GREEN = cols('1e4030', '2c5a40', '3f7a54', '5a9a6a', '80b886')
m = Model('engine', 192, 128)
m.part('body', None, (0, 24, 0))
m.box('body', 'frame', (-13, -12, -34), (26, 4, 68), BLACK, plain, light=0.04)
m.box('body', 'boiler', (-9, -30, -30), (18, 18, 40), GREEN, plain)
m.box('body', 'boiler2', (-11, -27, -29.5), (22, 12, 39), GREEN, plain, light=-0.02)
m.box('body', 'door', (-8, -29, -32), (16, 16, 2), BLACK, plain, light=0.05)
m.box('body', 'cab', (-13, -40, 10), (26, 28, 20), GREEN, plain, light=0.02)
m.box('body', 'roof', (-15, -43, 7), (30, 3, 26), D('red'), plain, light=0.03)
m.box('body', 'coal', (-12, -24, 30), (24, 12, 4), BLACK, stone(3, 0.3))
m.part('chimney', 'body', (0, -30, -24))
m.box('chimney', 'pipe', (-3, -10, -3), (6, 11, 6), BLACK, plain, light=0.04)
m.box('chimney', 'rim', (-4.5, -14, -4.5), (9, 4, 9), GOLD, plain, light=0.03)
m.box('body', 'dome', (-4, -34, -10), (8, 5, 8), GOLD, plain, light=0.04)
m.box('body', 'whistle', (-1, -34, 3), (2, 4, 2), GOLD, plain, light=0.08)
m.box('body', 'beam', (-14, -13, -37), (28, 6, 3), D('red'), plain)
for side, x in (('l', 7), ('r', -11)):
    m.box('body', 'buffer_' + side, (x, -12, -40), (4, 4, 3), TINM, plain, light=0.04, **({} if side == 'l' else {}))
m.box('body', 'lamp', (-2.5, -36, -33), (5, 6, 4), GOLD, plain, light=0.05)
m.part('wheel', None, (0, 0, 0))
wheel(m, 'wheel', 'disc', 8, 3, D('red'))
m.part('small', None, (0, 0, 0))
wheel(m, 'small', 'disc2_', 5, 3, D('red'))
m.part('rod', None, (0, 0, 0))
m.box('rod', 'bar', (-0.5, -1, -13), (1, 2, 27), TINM, plain, light=0.08)
m.part('key', None, (13, -2, 4))
m.box('key', 'shaft', (0, -1, -1), (5, 2, 2), GOLD, plain)
m.box('key', 'bow', (4.5, -3, -6), (1, 6, 12), GOLD, plain, light=0.05)


def spoked(s, name, r):
    def f(q, a, x, y):
        if q > r - 1.1:
            return TINM[2 + (y < 0)]
        if q > r - 2.3:
            return D('red')[3 if y < 0 else 2]
        if q < 1.0:
            return GOLD[3]
        if q < r * 0.28 + 0.4 or min(abs(x), abs(y), abs(abs(x) - abs(y)) * 0.7) < 0.7:
            return D('red')[2 if y < 0 else 1]
        return rgb('1c1a24')
    on_wheel(s, name, r, f)
    for i in range(3):
        for face in ('front', 'back', 'top', 'bottom'):
            fx, fy, fw, fh = s.faces(f'{name}{i}')[face]
            for y in range(fh):
                for x in range(fw):
                    s.px[fx + x, fy + y] = TINM[3 if face == 'top' else 2 if face != 'bottom' else 1]


@m.paint
def _(s, v):
    g = GOLD
    for n in ('boiler', 'boiler2'):
        for f in ('left', 'right', 'top'):
            fx, fy, fw, fh = s.faces(n)[f]
            for k in (3, 14, 25, 36):
                if f == 'top':
                    s.rect(n, f, 0, k, fw, 1, g, 0.05)
                else:
                    s.rect(n, f, k, 0, 1, fh, g, 0.05)
    for y in range(16):
        for x in range(16):
            q = math.hypot(x - 7.5, y - 7.5)
            if q > 8.2:
                s.put('door', 'front', x, y, (0, 0, 0, 0))
            elif 6.0 < q < 7.0:
                s.rect('door', 'front', x, y, 1, 1, g, 0.05)
    s.rect('door', 'front', 7, 7, 2, 2, g, 0.2)
    for f in ('left', 'right', 'front', 'back'):
        fx, fy, fw, fh = s.faces('cab')[f]
        w = 8 if f in ('left', 'right') else 7
        for x0 in ((6,) if f in ('left', 'right') else (3, fw - 10)):
            for y in range(5, 14):
                for x in range(x0, x0 + w):
                    rim = y in (5, 13) or x in (x0, x0 + w - 1)
                    s.rect('cab', f, x, y, 1, 1, g if rim else cols('ffd98a', 'ffe9b8', 'fff4d8'), 0.02)
        s.rect('cab', f, 1, 17, fw - 2, 1, g, 0.04)
    for y in range(18, 26):
        s.rect('cab', 'left', 8, y, 1, 1, g); s.rect('cab', 'right', 8, y, 1, 1, g)
    s.rect('lamp', 'front', 1, 1, 3, 3, cols('fff0b8', 'fffbe8'))
    spoked(s, 'disc', 8); spoked(s, 'disc2_', 5)
    for f in ('left', 'right'):
        fx, fy, fw, fh = s.faces('bow')[f]
        for (x, y) in ((2, 2), (3, 2), (2, 3), (3, 3), (8, 2), (9, 2), (8, 3), (9, 3), (0, 0), (0, 5), (11, 0), (11, 5)):
            s.px[fx + x, fy + y] = (0, 0, 0, 0)


m = Model('wagon', 192, 96)
CARS = [D('blue'), D('yellow'), D('red')]
m.part('body', None, (0, 24, 0))
m.box('body', 'frame', (-13, -12, -30), (26, 3, 60), BLACK, plain, light=0.04)
m.box('body', 'side_l', (11, -21, -30), (2, 9, 60), (lambda v: CARS[v]), plain)
m.box('body', 'side_r', (-13, -21, -30), (2, 9, 60), like='side_l', mirror=True)
m.box('body', 'end_f', (-11, -21, -30), (22, 9, 2), (lambda v: CARS[v]), plain, light=0.03)
m.box('body', 'end_b', (-11, -21, 28), (22, 9, 2), like='end_f')
m.box('body', 'planks', (-11, -13, -28), (22, 2, 56), Wd('pine'), plain)
m.box('body', 'bench', (-10, -16, -16), (20, 3, 9), Wd('cherry'), plain, light=0.02)
m.box('body', 'bench2', (-10, -16, 8), (20, 3, 9), like='bench')
m.box('body', 'hook', (-1.5, -11, -34), (3, 2, 5), TINM, plain, light=0.04)
m.part('wheel', None, (0, 0, 0))
wheel(m, 'wheel', 'disc', 6, 3, D('red'))


@m.paint
def _(s, v):
    w = D('white')
    for n, fs in (('side_l', ('left', 'right')), ('end_f', ('front', 'back'))):
        for f in fs:
            fx, fy, fw, fh = s.faces(n)[f]
            s.rect(n, f, 0, 0, fw, 1, GOLD, 0.06)
            s.rect(n, f, 2, 2, fw - 4, 1, w); s.rect(n, f, 2, 6, fw - 4, 1, w)
            for x in range(6, fw - 4, 9):
                s.rect(n, f, x, 3, 3, 3, w)
                s.rect(n, f, x + 1, 4, 1, 1, D('yellow') if v != 1 else D('red'), 0.05)
    for y in range(56):
        if y % 8 == 0:
            s.rect('planks', 'top', 0, y, 22, 1, Wd('pine'), -0.25)
    spoked(s, 'disc', 6)


m.variants = 3

# ================================================================== small toys
m = Model('yoyo', 48, 32)
m.part('disc', None, (0, 0, 0))
for k, (nm, z) in enumerate((('half', 0.5), ('back', -2.5))):
    for i, (h, w) in enumerate(round_boxes(4)):
        if k == 0:
            m.box('disc', f'half{i}', (-w / 2, -h / 2, z), (w, h, 2), D('red'), plain, grow=0.012 * i, light=0.03)
        else:
            m.box('disc', f'back{i}', (-w / 2, -h / 2, z), (w, h, 2), like=f'half{i}', grow=0.012 * i)
m.box('disc', 'pin', (-1, -1, -0.5), (2, 2, 1), Wd('pine'), plain)


@m.paint
def _(s, v):
    w = D('white')
    on_slab(s, 'half', 4, lambda q, a, x, y: GOLD[3] if q < 0.8 else w[3] if 1.6 < q < 2.7 else None, ('front', 'back'))


m = Model('top', 64, 64)
m.part('top', None, (0, 24, 0))
m.box('top', 'tip', (-1, -2, -1), (2, 2, 2), TINM, plain, light=0.05)
slab(m, 'top', 'low', 3, -4, 2, D('blue'))
slab(m, 'top', 'mid', 5, -6, 2, D('red'), light=0.02)
slab(m, 'top', 'wide', 6, -9, 3, D('yellow'), light=0.03)
slab(m, 'top', 'cap', 4, -10, 1, D('red'), light=0.04)
m.box('top', 'stem', (-1, -15, -1), (2, 5, 2), Wd('pine'), plain, light=0.03)


@m.paint
def _(s, v):
    # rings, which run together as it spins
    on_slab(s, 'wide', 6, lambda q, a, x, y: (D('blue')[3] if (int(a) // 45) % 2 else D('white')[3]) if q > 4.6 else None)
    for i in range(3):
        for f, x, y, sx in list(s.each(f'wide{i}')):
            if y == 1:
                s.rect(f'wide{i}', f, x, y, 1, 1, D('blue') if sx % 4 < 2 else D('white'))


# ================================================================== a bundle, and a parcel
m = Model('bundle', 64, 32)
m.part('body', None, (0, 24, 0))
m.box('body', 'sack', (-5, -7, -5), (10, 7, 10), D('red'), cloth(2.6, 0.12), round=0.06)
m.box('body', 'neck', (-3, -9, -3), (6, 2, 6), D('red'), cloth(1.8, 0.14), light=0.03)
for i, (x, z, ry) in enumerate(((-3.5, -1, 0), (3.5, -1, 0))):
    m.part(f'end{i}', 'body', (x * 0.4, -9, 0), (0, 30 * (1 if i else -1), 24 * (1 if i else -1)))
    m.box(f'end{i}', 'ear' if i == 0 else 'ear_', (-1.5, -5, -0.5), (3, 6, 1), *((D('red'), cloth(1.6, 0.14)) if i == 0 else ()), **({'light': 0.05} if i == 0 else {'like': 'ear', 'mirror': True}))


@m.paint
def _(s, v):
    for n in ('sack', 'neck', 'ear'):
        for f, x, y, sx in list(s.each(n)) + ([(('top'), x, y, x) for x in range(s.boxes[n][2]) for y in range(s.boxes[n][4])] if n != 'ear' else []):
            if (sx % 4, y % 4) in ((1, 1), (2, 1), (1, 2), (2, 2)):
                s.rect(n, f, x, y, 1, 1, D('white'))


m = Model('parcel', 64, 32)
KRAFT = cols('8a6238', 'a87c4a', 'c2965e', 'd6b07a', 'e6c898')
m.part('body', None, (0, 24, 0))
m.box('body', 'box', (-6, -7, -4), (12, 7, 9), KRAFT, plain)
m.box('body', 'band', (-6, -7, -1), (12, 7, 2), D('blue'), plain, grow=0.2, light=0.03)
m.box('body', 'band2', (-1, -7, -4), (2, 7, 9), D('blue'), plain, grow=0.25, light=0.05)
m.part('bow_l', 'body', (0.5, -7.2, 0.5), (0, 0, -24))
m.box('bow_l', 'loop', (0, -2, -1.5), (4, 2, 3), D('blue'), plain, light=0.06)
m.part('bow_r', 'body', (-0.5, -7.2, 0.5), (0, 0, 24))
m.box('bow_r', 'loop_', (-4, -2, -1.5), (4, 2, 3), like='loop', mirror=True)


@m.paint
def _(s, v):
    # a label, written on by somebody who has just learnt to
    s.rect('box', 'front', 8, 2, 3, 3, D('white'))
    s.put('box', 'front', 9, 3, rgb('c44a40')); s.put('box', 'front', 8, 3, rgb('c44a40')); s.put('box', 'front', 9, 4, rgb('4a6aac'))


# ================================================================== the music box
m = Model('musicbox', 128, 64)
LACQ = cols('3a1420', '581e2c', '7c2e3a', 'a0444a', 'c06a64')
m.part('body', None, (0, 24, 0))
m.box('body', 'base', (-16, -2, -9), (32, 2, 20), Wd('walnut'), plain)
m.box('body', 'chest', (-15, -11, -8), (30, 9, 18), LACQ, plain)
m.box('body', 'edge', (-15.5, -12, -8.5), (31, 1, 19), GOLD, plain, light=0.03)
m.part('lid', 'body', (0, -12, 10), (-78, 0, 0))
m.box('lid', 'cover', (-15, -3, -18), (30, 3, 18), LACQ, plain, light=0.03)
m.box('lid', 'mirror', (-13, 0.12, -16), (26, 0, 14), cols('9ab4c8', 'bcd2e0', 'dcecf4'), plain)
m.part('dancer', 'body', (0, -12, 1))
m.box('dancer', 'stand', (-3, -1, -3), (6, 1, 6), GOLD, plain, light=0.05)
slab(m, 'dancer', 'skirt', 4, -6, 1, D('pink'), cloth(1.5, 0.10), light=0.06)
m.box('dancer', 'frill', (-2, -5.4, -2), (4, 1, 4), D('white'), cloth(1.5, 0.10))
m.box('dancer', 'legs', (-0.5, -4.5, -0.5), (1, 4, 1), D('white'), plain)
m.box('dancer', 'bodice', (-1, -9, -0.5), (2, 3, 1), D('pink'), plain)
m.box('dancer', 'head', (-1, -11.5, -1), (2, 2, 2), TIN_FACE, plain)
m.box('dancer', 'hair', (-1, -12, -0.6), (2, 1, 2), D('brown'), plain, grow=0.2)
for side, x, r in (('l', 1, 32), ('r', -1, -32)):
    m.part('arm_' + side, 'dancer', (x, -8.6, 0), (0, 0, r))
    m.box('arm_' + side, 'arm_' + side, (-0.5, -3, -0.5), (1, 3, 1), TIN_FACE, plain)
    m.part('hand_' + side, 'arm_' + side, (0, -3, 0), (0, 0, -2 * r))
    m.box('hand_' + side, 'hand_' + side, (-0.5, -2.6, -0.5), (1, 3, 1), TIN_FACE, plain, light=0.04, grow=-0.02)
m.part('key', 'body', (15, -6, 1))
m.box('key', 'shaft', (0, -0.5, -0.5), (4, 1, 1), GOLD, plain)
m.box('key', 'bow', (3.5, -2, -3), (1, 4, 6), GOLD, plain, light=0.05)


@m.paint
def _(s, v):
    # gilt scrolls on the front of it, a moon among stars
    g = GOLD
    fx, fy, fw, fh = s.faces('chest')['front']
    for x in range(2, fw - 2):
        s.rect('chest', 'front', x, 1, 1, 1, g, 0.02); s.rect('chest', 'front', x, 7, 1, 1, g, 0.0)
    for y in range(1, 8):
        s.rect('chest', 'front', 2, y, 1, 1, g); s.rect('chest', 'front', fw - 3, y, 1, 1, g)
    for (x, y) in ((14, 2), (13, 3), (13, 4), (13, 5), (14, 6), (15, 6), (15, 2)):
        s.rect('chest', 'front', x, y, 1, 1, g, 0.15)
    for (x, y) in ((6, 4), (9, 3), (10, 5), (19, 3), (21, 5), (24, 4)):
        s.rect('chest', 'front', x, y, 1, 1, g, 0.2)
    for f in ('left', 'right'):
        s.rect('chest', f, 2, 1, 14, 1, g); s.rect('chest', f, 2, 7, 14, 1, g)
        fx, fy, fw, fh = s.faces('bow')[f]
        for (x, y) in ((1, 1), (1, 2), (4, 1), (4, 2)):
            s.px[fx + x, fy + y] = (0, 0, 0, 0)
    fx, fy, fw, fh = s.faces('chest')['top']
    for y in range(fh):
        for x in range(fw):
            s.px[fx + x, fy + y] = D('red')[1 + (_hash(x // 2, y // 2, 4) > 0.5)]
    for f in ('top', 'bottom'):
        fx, fy, fw, fh = s.faces('mirror')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = rgb('e8f4fa') if (x - y) % 17 in (3, 4, 6) else rgb('b4ccdc') if x in (0, fw - 1) or y in (0, fh - 1) else rgb('c8dce8')


# ================================================================== the shadow of the branches: flat, and all of one colour
m = Model('branch', 128, 128)
SH = cols('08060e', '0c0914', '110d1a')
m.part('arm', None, (0, 0, 0))
m.box('arm', 'bough', (-7, -4, 0), (14, 60, 0), SH, plain)
for i, (x, y, rot, n) in enumerate(((-6, -2, -46, 30), (-3, -4, -20, 38), (1, -5, 2, 42), (4, -4, 22, 36), (7, 2, 56, 26))):
    m.part(f'f{i}', 'arm', (x, y, 0), (0, 0, rot))
    m.box(f'f{i}', f'a{i}', (-3, -n // 2 - 2, 0), (6, n // 2 + 3, 0), SH, plain)
    m.part(f'g{i}', f'f{i}', (0, -n // 2, 0), (0, 0, -rot * 0.35))
    m.box(f'g{i}', f'b{i}', (-4, -n // 2 - 2, 0), (8, n // 2 + 3, 0), SH, plain)


@m.paint
def _(s, v):
    # each piece is a crooked twig: wide where it begins, thin where it ends, with side twigs
    for name in [b[0] for b in m_branch.boxes]:
        for f in ('front', 'back'):
            fx, fy, fw, fh = s.faces(name)[f]
            for y in range(fh):
                up = 1.0 - y / max(1, fh - 1)                       # 0 at the root
                bend = math.sin(up * 5.0 + len(name) + ord(name[-1])) * (0.7 if name != 'bough' else 1.4)
                if name == 'bough':
                    half = 5.6 - (1 - up) * 3.0
                elif name[0] == 'a':
                    half = 2.2 - up * 0.6
                else:
                    half = 1.5 * (1 - up) + 0.35
                for x in range(fw):
                    q = abs(x - (fw - 1) / 2 - bend)
                    twig = name != 'bough' and y % 7 == 3 and q < half + 2.0 * _hash(y, ord(name[-1]), 3) and (x - (fw - 1) / 2 > 0) == (y % 2 == 0)
                    twig2 = name != 'bough' and y % 7 == 2 and half + 1.0 < q < half + 2.6 and (x - (fw - 1) / 2 > 0) == (y % 2 == 1)
                    bark = name == 'bough' and q < half + 1.2 and _hash(y // 2, int(x > fw / 2), 7) > 0.55
                    if not (q <= half or twig or twig2 or bark):
                        s.px[fx + x, fy + y] = (0, 0, 0, 0)


m_branch = m


import bed_mobs2                                                        # those of the later nights
import bed_beasts                                                       # the moth and the hamster
import bed_sitter                                                       # the one on the chair
import bed_mobs3                                                        # the hand
import bed_fears                                                       # what other children are afraid of
import bed_bogey                                                        # and the one it is all about


# ------------------------------------------------------------------ what it all comes to
def write_java():
    body = '\n\n'.join(MODELS[n].java() for n in MODELS)
    text = '''package com.windykindy49.dreamrift.bed.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.util.math.Direction;

import java.util.Set;

/** Written by tools/bed_mobs.py, which draws the skins as well: the forms of whoever moves in the chapter. Not to be edited by hand. */
final class BedForms {
    /** The two sides of what has no thickness: where nothing is culled each is laid down by itself, a hair apart, since both in one plane would flicker. */
''' + ''.join(f'    private static final Set<Direction> {n} = Set.of(Direction.{d});\n' for n, d in (('ONE', 'WEST'), ('OTHER', 'EAST'), ('TOP', 'DOWN'), ('UNDER', 'UP'), ('FORE', 'NORTH'), ('HIND', 'SOUTH')) if f'F, {n})' in body) + '''
    private BedForms() {
    }

''' + body + '\n}\n'
    text = __import__('re').sub(r'ModelPartData (p_\w+) = (?!.*)', '', text)
    # a part nothing hangs on need not have a name
    import re
    for name in set(re.findall(r'ModelPartData (p_\w+) =', text)):
        pass
    out = []
    for block in text.split('    static TexturedModelData '):
        for v in set(re.findall(r'ModelPartData (p_\w+) =', block)):
            if len(re.findall(r'\b' + v + r'\b', block)) == 1:
                block = block.replace(f'ModelPartData {v} = ', '')
        out.append(block)
    open(JAVA, 'w', encoding='utf-8').write('    static TexturedModelData '.join(out))


def skins():
    n = 0
    for name, m in MODELS.items():
        for v in range(getattr(m, 'variants', 1)):
            s = m.skin(v)
            s.save(f'entity/underbed/{name}' + (f'_{v}' if getattr(m, 'variants', 1) > 1 else '') + '.png')
            n += 1
            if getattr(m, 'whole', None) and s.glow.img.getbbox():
                s.glow.save(f'entity/underbed/{name}' + (f'_{v}' if v else '') + '_glow.png'); n += 1
        if hasattr(m, 'glow'):
            m.glow(m.skin(getattr(m, 'variants', 1) - 1)).save(f'entity/underbed/{name}_glow.png')
            n += 1
        for more, f in getattr(m, 'more', {}).items():
            f(m.skin(0)).save(f'entity/underbed/{name}_{more}.png')
            n += 1
    print(n, 'skins of the chapter')


def look(out, names):
    sys.path.insert(0, os.path.join(HERE, 'preview'))
    from render import quads, draw
    rows = []
    for spec in names:
        name, _, v = spec.partition(':')
        m = MODELS[name]
        v = int(v or 0)
        sk = m.skin(v)
        tex = [(sk.img, False)] + ([(sk.glow.img, True)] if getattr(m, 'whole', None) else [(m.glow(sk).img, True)] if hasattr(m, 'glow') and v == getattr(m, 'variants', 1) - 1 else [])
        poses = POSES.get(name, [{}])
        ims = []
        for p in poses:
            qs = quads(m.tree(p))
            for y, pt in ((-35, 18), (-90, 8), (145, 18)) if len(poses) == 1 else ((-35, 18), (145, 14)):
                ims.append(draw(qs, tex, yaw=y, pitch=pt, px=SCALE.get(name, 8), bg=(96, 92, 110, 255)))
        w, h = sum(i.width for i in ims) + 8 * len(ims), max(i.height for i in ims)
        r = Image.new('RGBA', (w, h), (96, 92, 110, 255)); x = 0
        for i in ims:
            r.paste(i, (x, h - i.height)); x += i.width + 8
        rows.append(r)
    W, H = max(r.width for r in rows), sum(r.height for r in rows)
    o = Image.new('RGB', (W, H), (96, 92, 110)); y = 0
    for r in rows:
        o.paste(r.convert('RGB'), (0, y)); y += r.height
    o.save(out); print(out, o.size)


SCALE.update({'tinling': 16, 'engine': 4, 'wagon': 4, 'car': 5, 'bear': 5, 'tin': 6, 'captain': 6, 'branch': 4, 'musicbox': 7, 'sock': 7})
POSES.update({
    'sock': [{'length': {'move': (0, 0, 9)}, 'tail': {'move': (0, 0, 20)}, 'pair': {'move': (26, 0, 0)}, 'jaw': {'rot': (14, 0, 0)}}],
    'tin': [{'arm_r': {'rot': (-52, 0, 0)}, 'rifle': {'rot': (52, 0, 0)}, 'arm_l': {'rot': (-60, 24, 0)}, 'spring': H}, {'arm_r': {'rot': (-80, 0, 0)}, 'rifle': {'rot': (80, 0, 0)}, 'arm_l': {'rot': (-80, 30, 0)}, 'leg_l': {'rot': (40, 0, 0)}, 'leg_r': {'rot': (-40, 0, 0)}, 'key': H}],
    'captain': [{'arm_r': {'rot': (0, 0, 8)}, 'arm_l': {'rot': (0, 0, -8)}}],
    'tinling': [{'arm_r': {'rot': (-20, 0, 0)}, 'rifle': {'rot': (-63, 0, 0)}, 'arm_l': {'rot': (-20, 0, 0)}}, {'arm_r': {'rot': (-80, 0, 0)}, 'rifle': {'rot': (80, 0, 0)}, 'arm_l': {'rot': (-78, 28, 0)}, 'leg_l': {'rot': (30, 0, 0)}, 'leg_r': {'rot': (-30, 0, 0)}}],
    'car': [{'wheel': {'move': (12, 19, -16)}}],
    'engine': [{'wheel': {'move': (13, 16, 6)}, 'small': {'move': (13, 19, -22)}, 'rod': {'move': (15, 16, 6)}}],
    'wagon': [{'wheel': {'move': (13, 18, -18)}}],
})

if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'look':
        look(sys.argv[2], sys.argv[3:] or list(MODELS))
    else:
        write_java()
        skins()
