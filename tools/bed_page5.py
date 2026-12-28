"""«Under the bed»: the larger pictures of other children's rooms and of the books: whoever is cut out of paper, the flaps of the house and what is behind them, the pike, he who comes with the thunder,
what is chalked on the boards, what one sees out of each window.
    python3 tools/bed_page5.py [part of a name ...]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image, ImageDraw
from px import rgb, save
from tone import tones, blend
from skin import _hash
from stuff import CLEAR, nz
from bed_tex import DYES
from bed_tex5 import PRINT

MADE = {}
INK = rgb('241f33')


def pic(path):
    def deco(f):
        MADE[path] = f
        return f
    return deco


def P(k, i=2):
    return rgb(PRINT[k][i])


class Leaf:
    """A sheet one cuts out of: flat colours, laid on one over another, each with its own line round it."""
    def __init__(self, w, h, ground=None):
        self.w, self.h = w, h
        self.im = Image.new('RGBA', (w, h), ground or CLEAR)
        self.d = ImageDraw.Draw(self.im)

    def poly(self, c, *p, line=INK, width=1):
        q = [(p[i], p[i + 1]) for i in range(0, len(p), 2)]
        self.d.polygon(q, fill=c)
        if line:
            self.d.line(q + [q[0]], fill=line, width=width)
        return self

    def oval(self, c, x0, y0, x1, y1, line=INK, width=1):
        self.d.ellipse((x0, y0, x1, y1), fill=c, outline=line, width=width if line else 0)
        return self

    def box(self, c, x0, y0, x1, y1, line=INK, width=1):
        self.d.rectangle((x0, y0, x1, y1), fill=c, outline=line, width=width if line else 0)
        return self

    def line(self, c, *p, width=1):
        self.d.line([(p[i], p[i + 1]) for i in range(0, len(p), 2)], fill=c, width=width)
        return self

    def arc(self, c, x0, y0, x1, y1, a, b, width=1):
        self.d.arc((x0, y0, x1, y1), a, b, fill=c, width=width)
        return self

    def smooth(self, c, pts, line=INK, width=1, closed=True):
        """A shape through points, its corners rounded."""
        n = len(pts)
        out = []
        for i in range(n if closed else n - 1):
            p0, p1, p2, p3 = (pts[(i + k) % n] if closed else pts[max(0, min(n - 1, i + k))] for k in (-1, 0, 1, 2))
            for s in range(8):
                t = s / 8.0
                out.append(tuple(0.5 * ((2 * p1[a]) + (-p0[a] + p2[a]) * t + (2 * p0[a] - 5 * p1[a] + 4 * p2[a] - p3[a]) * t * t + (-p0[a] + 3 * p1[a] - 3 * p2[a] + p3[a]) * t ** 3) for a in (0, 1)))
        if not closed:
            out.append(pts[-1])
            self.d.line(out, fill=c, width=width)
            return self
        self.d.polygon(out, fill=c)
        if line:
            self.d.line(out + [out[0]], fill=line, width=width)
        return self

    def paste(self, other, x, y):
        self.im.alpha_composite(other.im if isinstance(other, Leaf) else other, (x, y))
        return self


def printed(img, seed=700, dots=0.10):
    """The grain of the paper and the screen of the print over whatever has been laid there."""
    out = img.copy()
    px, q = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            c = px[x, y]
            if c[3]:
                v = 1.0 + (nz(x % 64, y % 64, seed, 4, 4) - 0.5) * 0.10 + (nz(x % 64, y % 64, seed + 1, 1.3, 6) - 0.5) * 0.05 - (dots if (x % 4 == 1 and y % 4 == 1) or (x % 4 == 3 and y % 4 == 3) else 0.0)
                q[x, y] = tuple(max(0, min(255, int(c[i] * v + 3))) for i in range(3)) + (c[3],)
    return out


def cut(img, rim=rgb('f6f0de'), wide=2):
    """Cut out along the outline: a hand's breadth of white paper is left round it."""
    out = Image.new('RGBA', img.size, CLEAR)
    a = img.getchannel('A').load()
    q = out.load()
    for y in range(img.height):
        for x in range(img.width):
            if a[x, y]:
                continue
            near = False
            for dy in range(-wide, wide + 1):
                for dx in range(-wide, wide + 1):
                    if dx * dx + dy * dy <= wide * wide + 1 and 0 <= x + dx < img.width and 0 <= y + dy < img.height and a[x + dx, y + dy]:
                        near = True
            if near:
                q[x, y] = rim
    out.alpha_composite(img)
    return out


# ================================================================== the folded book
def wolf(run):
    l = Leaf(128, 112)
    fur, dark, pale = P('gray', 1), rgb('4e4a5a'), P('gray', 3)
    # the tail, the legs on the far side, the body, the legs on the near side
    l.smooth(dark, [(34, 52), (20, 44), (6, 30), (3, 42), (10, 56), (24, 64), (36, 62)])
    far = [[(44, 66), (40, 84), (30, 100), (38, 103), (48, 88), (54, 70)], [(80, 66), (90, 82), (100, 94), (108, 92), (98, 78), (90, 62)]] if run else [[(44, 66), (50, 84), (58, 98), (66, 97), (58, 82), (54, 66)], [(82, 66), (78, 84), (68, 98), (76, 102), (88, 86), (92, 66)]]
    for f in far:
        l.smooth(dark, f)
    l.smooth(fur, [(28, 56), (40, 44), (62, 42), (80, 36), (94, 40), (96, 58), (86, 70), (60, 74), (38, 70)])
    l.smooth(pale, [(48, 72), (66, 64), (88, 64), (84, 71), (62, 76)], line=None)
    near = [[(34, 60), (44, 78), (54, 96), (64, 96), (54, 78), (50, 62)], [(84, 60), (80, 80), (70, 98), (78, 102), (90, 86), (96, 62)]] if run else [[(32, 60), (30, 80), (20, 98), (28, 102), (42, 86), (48, 64)], [(84, 60), (94, 80), (106, 96), (114, 93), (102, 76), (96, 60)]]
    for f in near:
        l.smooth(fur, f)
    # the ruff and the head: an ear laid back, a long mouth with all it has in it
    for i in range(5):
        l.poly(dark, 78 + i * 3, 30 + i * 6, 88 + i * 2, 44 + i * 4, 72 + i * 4, 44 + i * 6)
    l.poly(dark, 82, 24, 86, 6, 95, 20)
    l.smooth(fur, [(80, 34), (84, 22), (96, 17), (108, 22), (126, 28), (125, 33), (108, 36), (100, 46), (86, 48)])
    l.poly(fur, 90, 20, 94, 3, 102, 18)
    l.poly(P('rose'), 94, 17, 95, 9, 99, 17, line=None)
    l.poly(INK, 104, 36, 126, 33, 122, 41, 106, 47, line=None)
    l.smooth(fur, [(96, 46), (106, 44), (120, 40), (122, 44), (108, 52), (96, 52)])
    for i in range(5):
        l.poly(rgb('fffaf0'), 106 + i * 4, 35, 109 + i * 4, 34, 107.5 + i * 4, 40, line=None).poly(rgb('fffaf0'), 105 + i * 3.4, 45 - i, 107.6 + i * 3.4, 44 - i, 106.4 + i * 3.4, 39.6 - i * 0.6, line=None)
    l.oval(INK, 121, 25, 127, 30, line=None)
    l.oval(P('gold'), 98, 23, 104, 28).box(INK, 101, 24, 102, 27, line=None)
    l.line(INK, 96, 21, 105, 23, width=2)
    # strokes of a brush for the coat
    for i in range(26):
        x, y = 34 + int(_hash(i, 1, 701) * 52), 47 + int(_hash(i, 2, 701) * 18)
        l.line(dark, x, y, x - 4, y + 2)
    return cut(printed(l.im))


def hare(run):
    l = Leaf(64, 80)
    fur, pale = P('bark', 3), P('cream')
    l.oval(pale, 5, 44, 15, 54)
    if run:
        l.smooth(fur, [(14, 56), (6, 70), (2, 74), (12, 76), (22, 66), (24, 56)]).smooth(fur, [(38, 56), (50, 66), (58, 66), (56, 71), (46, 71), (36, 64)])
    else:
        l.smooth(fur, [(16, 56), (24, 68), (30, 74), (22, 77), (14, 70), (10, 58)]).smooth(fur, [(38, 56), (38, 70), (32, 76), (42, 77), (46, 68), (46, 56)])
    l.smooth(fur, [(10, 52), (18, 40), (32, 38), (44, 42), (46, 54), (36, 62), (18, 62)])
    l.smooth(fur, [(40, 34), (34, 14), (36, 4), (42, 14), (46, 32)]).smooth(P('rose'), [(40, 28), (37, 14), (38, 9), (41, 16), (43, 28)], line=None).smooth(fur, [(46, 34), (46, 12), (52, 4), (53, 16), (52, 34)])
    l.smooth(fur, [(38, 40), (42, 30), (52, 30), (60, 38), (58, 46), (46, 49)])
    l.oval(INK, 50, 35, 54, 39, line=None).box(rgb('fffaf0'), 51, 36, 52, 36, line=None).oval(P('rose'), 58, 39, 62, 42, line=None)
    l.smooth(P('red'), [(16, 44), (28, 39), (41, 43), (42, 56), (28, 60), (17, 56)]).line(INK, 30, 40, 31, 59)
    for y in (45, 51, 56):
        l.oval(P('gold'), 32, y, 35, y + 3, line=None)
    return cut(printed(l.im))


def tab(last):
    """A strip one pulls, with a hand on it that shows how."""
    l = Leaf(48, 80)
    c = P('gold') if last else P('red')
    l.poly(c, 6, 26, 24, 4, 42, 26, 34, 26, 34, 78, 14, 78, 14, 26, width=2)
    l.poly(P('gold', 3) if last else P('red', 3), 12, 24, 24, 9, 36, 24, line=None)
    skin = P('cream')
    l.smooth(skin, [(18, 58), (17, 46), (20, 38), (23, 38), (23, 48), (33, 49), (34, 60), (30, 68), (21, 68)])
    for x in (25, 28, 31):
        l.line(INK, x, 49, x, 56)
    l.box(P('white'), 19, 68, 32, 74)
    if last:
        for k in range(5):
            a = math.pi * 2 * k / 5 - math.pi / 2
            l.line(P('white'), 24, 20, 24 + math.cos(a) * 5, 20 + math.sin(a) * 5, width=2)
    return cut(printed(l.im))


def friend(n):
    """The five who hide: a mouse in an apron, a frog with a trumpet, a hedgehog with an apple, a snail that has brought its house, and a boy with a paper hat."""
    l = Leaf(64, 96)
    if n == 0:
        fur = P('gray', 3)
        l.oval(fur, 6, 8, 28, 30).oval(P('rose', 3), 10, 12, 24, 26, line=None).oval(fur, 36, 8, 58, 30).oval(P('rose', 3), 40, 12, 54, 26, line=None)
        l.smooth(P('sky'), [(20, 48), (32, 44), (44, 48), (52, 88), (12, 88)]).smooth(rgb('fffaf0'), [(25, 56), (39, 56), (44, 86), (20, 86)])
        l.smooth(fur, [(18, 34), (24, 20), (40, 20), (46, 34), (40, 46), (32, 50), (24, 46)])
        l.oval(P('red'), 29, 42, 35, 47, line=None).oval(INK, 24, 30, 28, 35, line=None).oval(INK, 36, 30, 40, 35, line=None)
        l.line(INK, 30, 43, 16, 40).line(INK, 30, 44, 16, 46).line(INK, 34, 43, 48, 40).line(INK, 34, 44, 48, 46)
        l.smooth(fur, [(16, 56), (8, 66), (10, 72), (20, 64)]).smooth(fur, [(48, 56), (56, 44), (60, 46), (54, 62)])
        l.box(P('red'), 24, 72, 32, 80).box(P('gray', 1), 18, 87, 28, 92).box(P('gray', 1), 36, 87, 46, 92)
    elif n == 1:
        skin = P('grass')
        l.smooth(skin, [(16, 60), (32, 50), (48, 60), (50, 84), (32, 92), (14, 84)]).smooth(P('cream'), [(24, 62), (32, 58), (40, 62), (42, 82), (32, 88), (22, 82)], line=None)
        l.smooth(skin, [(10, 36), (18, 24), (32, 28), (46, 24), (54, 36), (46, 52), (18, 52)])
        l.oval(skin, 12, 12, 28, 30).oval(rgb('fffaf0'), 15, 15, 25, 26).oval(INK, 19, 19, 23, 24, line=None).oval(skin, 36, 12, 52, 30).oval(rgb('fffaf0'), 39, 15, 49, 26).oval(INK, 41, 19, 45, 24, line=None)
        l.arc(INK, 18, 26, 46, 48, 20, 160, width=2)
        l.poly(P('gold'), 34, 44, 54, 52, 62, 46, 62, 66, 54, 60, 36, 50).line(P('gold', 0), 40, 48, 54, 56)
        l.smooth(skin, [(44, 64), (50, 54), (46, 50), (40, 58)]).smooth(P('leaf'), [(12, 84), (2, 90), (6, 94), (24, 92)]).smooth(P('leaf'), [(52, 84), (62, 90), (58, 94), (40, 92)])
    elif n == 2:
        for i in range(17):
            a = math.pi * (0.92 + i / 16.0 * 1.16)
            l.poly(P('bark'), 32 + math.cos(a - 0.12) * 20, 54 + math.sin(a - 0.12) * 24, 32 + math.cos(a) * 31, 54 + math.sin(a) * 36, 32 + math.cos(a + 0.12) * 20, 54 + math.sin(a + 0.12) * 24)
        l.smooth(P('bark', 1), [(10, 54), (18, 32), (32, 26), (46, 32), (54, 54), (50, 84), (14, 84)]).smooth(P('cream'), [(18, 52), (32, 42), (46, 52), (46, 80), (32, 88), (18, 80)])
        l.smooth(P('cream'), [(18, 46), (24, 36), (40, 36), (46, 46), (32, 60)]).oval(INK, 29, 54, 35, 60, line=None).oval(INK, 23, 43, 27, 48, line=None).oval(INK, 37, 43, 41, 48, line=None)
        l.oval(P('rose'), 18, 49, 23, 53, line=None).oval(P('rose'), 41, 49, 46, 53, line=None)
        l.oval(P('red'), 23, 10, 41, 27).line(P('bark'), 32, 12, 34, 5, width=2).poly(P('leaf'), 34, 8, 42, 4, 40, 10).oval(P('bark'), 16, 84, 28, 92).oval(P('bark'), 36, 84, 48, 92)
        l.oval(P('cream'), 14, 62, 22, 70).oval(P('cream'), 42, 62, 50, 70)
    elif n == 3:
        l.smooth(P('gold', 3), [(4, 86), (14, 78), (44, 80), (48, 54), (56, 50), (60, 60), (56, 88), (40, 93), (8, 93)])
        l.oval(P('orange'), 8, 34, 48, 82, width=2)
        for i, r in enumerate((17, 12, 7)):
            l.arc(P('red', 0), 28 - r + i, 58 - r * 1.15, 28 + r + i, 58 + r * 1.15, 0, 300 + i * 20, width=2)
        l.box(P('sky'), 13, 48, 21, 57).line(INK, 17, 48, 17, 57).line(INK, 13, 52, 21, 52).box(P('bark'), 29, 66, 38, 80).box(P('red', 1), 32, 24, 39, 40)
        for i in range(3):
            l.oval(rgb('fffaf0'), 33 + i * 5, 16 - i * 5, 40 + i * 6, 22 - i * 5, line=None)
        l.line(INK, 52, 52, 48, 38, width=2).line(INK, 57, 52, 59, 38, width=2).oval(rgb('fffaf0'), 45, 33, 51, 39).oval(rgb('fffaf0'), 56, 33, 62, 39).oval(INK, 48, 35, 50, 37, line=None).oval(INK, 58, 35, 60, 37, line=None).arc(INK, 50, 56, 58, 62, 20, 170)
    else:
        skin = P('cream')
        l.box(P('sea'), 20, 74, 29, 90).box(P('sea'), 35, 74, 44, 90).box(P('bark'), 17, 88, 29, 93).box(P('bark'), 35, 88, 47, 93)
        l.smooth(P('white'), [(18, 54), (32, 50), (46, 54), (47, 76), (17, 76)])
        for y in (58, 64, 70):
            l.line(P('sea'), 18, y, 46, y, width=2)
        l.smooth(skin, [(17, 40), (20, 28), (44, 28), (47, 40), (40, 51), (24, 51)]).oval(P('rose'), 19, 41, 25, 45, line=None).oval(P('rose'), 39, 41, 45, 45, line=None)
        l.oval(INK, 25, 36, 28, 40, line=None).oval(INK, 36, 36, 39, 40, line=None).arc(INK, 26, 38, 38, 47, 20, 160, width=2)
        l.poly(P('bark'), 17, 34, 20, 26, 44, 26, 47, 34, 40, 31, 34, 33, 28, 30, 22, 33)
        # a hat out of a newspaper
        l.poly(rgb('fffaf0'), 8, 30, 32, 6, 56, 30).poly(P('white', 1), 32, 6, 32, 30, 56, 30, line=None).line(INK, 8, 30, 32, 6, 56, 30, 8, 30)
        for y in (18, 22, 26):
            l.line(P('gray'), 32 - (y - 6) * 0.7, y, 28, y).line(P('gray'), 36, y, 32 + (y - 6) * 0.7, y)
        l.smooth(P('white'), [(17, 56), (6, 66), (9, 71), (19, 64)]).smooth(P('white'), [(47, 56), (58, 44), (62, 48), (52, 64)]).oval(skin, 3, 66, 11, 74).oval(skin, 56, 38, 63, 46)
    return cut(printed(l.im))


@pic('entity/underbed/paper_folk')
def paper_folk():
    out = Image.new('RGBA', (512, 256), CLEAR)
    for i in range(2):
        out.alpha_composite(wolf(i), (i * 128, 0))
        out.alpha_composite(hare(i), (256 + i * 64, 0))
        out.alpha_composite(tab(i), (384 + i * 48, 0))
    for i in range(5):
        out.alpha_composite(friend(i), (i * 64, 112))
    return out


# ================================================================== the house with flaps
W9 = 144


def frame_of(l, c, edge):
    l.box(c, 0, 0, W9 - 1, W9 - 1, line=INK, width=2)
    l.box(None, 6, 6, W9 - 7, W9 - 7, line=edge, width=3)


def flap(n):
    l = Leaf(W9, W9)
    if n == 0:
        # shutters, green, with a heart sawn out of each
        frame_of(l, P('leaf'), P('leaf', 3))
        l.line(INK, 72, 4, 72, 140, width=2)
        for x0 in (12, 78):
            for y in range(48, 132, 8):
                l.box(P('leaf', 1), x0, y, x0 + 54, y + 5, line=P('leaf', 0))
            cx = x0 + 27
            l.oval(INK, cx - 11, 18, cx, 29, line=None).oval(INK, cx, 18, cx + 11, 29, line=None).poly(INK, cx - 10, 26, cx + 10, 26, cx, 39, line=None)
    elif n == 1:
        # curtains, a sill, and a pot
        frame_of(l, P('sky', 3), P('white'))
        l.poly(P('sky'), 14, 130, 60, 14, 84, 14, 38, 130, line=None)
        l.smooth(P('red'), [(10, 10), (62, 10), (52, 50), (20, 86), (10, 90)]).smooth(P('red'), [(134, 10), (82, 10), (92, 50), (124, 86), (134, 90)])
        for x in range(16, 130, 12):
            l.line(P('red', 0), x, 12, x + (4 if x < 72 else -4), 40)
        l.box(P('bark'), 8, 120, 135, 134).poly(P('orange'), 54, 92, 90, 92, 84, 120, 60, 120)
        for i in range(9):
            a = math.pi * (1.1 + i * 0.1)
            l.line(P('leaf'), 72, 92, 72 + math.cos(a) * 30, 92 + math.sin(a) * 34, width=3)
            l.oval(P('gold') if i % 2 else P('rose'), 68 + math.cos(a) * 30, 88 + math.sin(a) * 34, 78 + math.cos(a) * 30, 98 + math.sin(a) * 34)
    elif n == 2:
        # a round window with a cross
        frame_of(l, P('rose', 1), P('cream'))
        l.oval(P('cream'), 16, 16, 128, 128, width=2).oval(P('sea', 1), 26, 26, 118, 118, width=2).box(P('cream'), 68, 26, 76, 118, line=None).box(P('cream'), 26, 68, 118, 76, line=None)
        for x, y in ((40, 40), (92, 44), (50, 92), (100, 96)):
            l.line(P('white'), x, y, x + 6, y - 6, width=2)
        for a in range(8):
            l.oval(P('gold'), 69 + math.cos(a * 0.785) * 60, 69 + math.sin(a * 0.785) * 60, 75 + math.cos(a * 0.785) * 60, 75 + math.sin(a * 0.785) * 60)
    elif n == 3:
        # a little door with a pane, a knocker and a slot for letters
        frame_of(l, P('sea'), P('sea', 3))
        l.box(P('sea', 1), 20, 84, 64, 130).box(P('sea', 1), 80, 84, 124, 130).box(P('gold', 3), 26, 18, 118, 70, width=2)
        for x in (56, 88):
            l.line(INK, x, 18, x, 70, width=2)
        l.line(INK, 26, 44, 118, 44, width=2).oval(P('gold'), 62, 70, 82, 90, line=INK, width=3).box(P('gold'), 52, 112, 92, 120).box(INK, 56, 115, 88, 117, line=None)
    elif n == 4:
        # a blind, half let down, with a tassel; a cat's back behind it
        frame_of(l, P('night', 3), P('cream'))
        l.oval(P('gold'), 88, 82, 122, 116, line=None).smooth(INK, [(24, 130), (28, 100), (40, 92), (44, 78), (50, 90), (58, 90), (64, 78), (66, 96), (74, 112), (76, 130)], line=None)
        for i in range(8):
            l.box(P('gold', 3) if i % 2 else P('cream'), 11, 11 + i * 9, 132, 20 + i * 9)
        l.line(INK, 72, 83, 72, 98).oval(P('red'), 67, 97, 77, 111)
    elif n == 5:
        # shutters in stripes, a string of washing before them
        frame_of(l, P('white'), P('sea'))
        for x in range(12, 132, 20):
            l.box(P('sky'), x, 10, x + 9, 133, line=None)
        l.line(INK, 72, 6, 72, 138, width=2).line(INK, 8, 40, 72, 50, 136, 38)
        l.poly(P('red'), 24, 46, 52, 49, 54, 84, 40, 84, 38, 64, 35, 84, 22, 84).poly(P('gold'), 82, 50, 90, 46, 104, 44, 114, 46, 122, 58, 114, 62, 113, 86, 88, 88, 88, 64, 80, 62)
        for x, y in ((27, 43), (49, 46), (89, 44), (113, 41)):
            l.box(P('bark'), x, y, x + 3, y + 9)
    elif n == 6:
        # bricks: a window that somebody has walled up, and it is a flap all the same
        frame_of(l, P('red', 1), P('red', 0))
        for j in range(9):
            for i in range(-1, 6):
                x = 10 + i * 24 + (j % 2) * 12
                if x > 128 or x + 22 < 14:
                    continue
                l.box(P('red', 1 + int(_hash(i, j, 711) * 3)), max(10, x), 10 + j * 14, min(133, x + 22), 22 + j * 14, line=P('cream', 0))
        l.smooth(P('leaf'), [(8, 8), (30, 14), (26, 34), (40, 52), (22, 60), (30, 88), (12, 96), (8, 60)])
        for i in range(14):
            x, y = 12 + int(_hash(i, 3, 712) * 22), 14 + int(_hash(i, 4, 712) * 78)
            l.poly(P('grass'), x, y, x + 7, y + 3, x + 2, y + 8)
    else:
        # lattice, with roses that have grown through it
        frame_of(l, P('violet', 1), P('violet', 3))
        for i in range(-6, 8):
            l.line(P('cream'), 10 + i * 20, 10, 10 + i * 20 + 124, 134, width=4).line(P('cream'), 134 - i * 20, 10, 134 - i * 20 - 124, 134, width=4)
        l.box(None, 0, 0, W9 - 1, W9 - 1, line=INK, width=2)
        l.d.rectangle((2, 2, W9 - 3, 9), fill=P('violet', 3)); l.d.rectangle((2, W9 - 10, W9 - 3, W9 - 3), fill=P('violet', 3)); l.d.rectangle((2, 2, 9, W9 - 3), fill=P('violet', 3)); l.d.rectangle((W9 - 10, 2, W9 - 3, W9 - 3), fill=P('violet', 3))
        for i, (x, y) in enumerate(((30, 104), (52, 84), (84, 96), (104, 60), (64, 44), (112, 112))):
            l.poly(P('leaf'), x - 14, y + 4, x - 4, y - 2, x - 2, y + 8).oval(P('red' if i % 2 else 'rose'), x - 9, y - 9, x + 9, y + 9).arc(INK, x - 5, y - 5, x + 5, y + 5, 30, 300)
    return printed(l.im, 720 + n * 2, 0.07)


@pic('entity/underbed/paper_flaps')
def paper_flaps():
    out = Image.new('RGBA', (W9 * 4, W9 * 2), CLEAR)
    for i in range(8):
        out.paste(flap(i), (i % 4 * W9, i // 4 * W9))
    return out


def behind(n):
    l = Leaf(W9, W9)
    wall = [P('cream'), P('sky', 3), P('rose', 3), P('grass', 3), P('gold', 3), P('white', 2)][n % 6]
    l.box(wall, 0, 0, 143, 143, line=None)
    for x in range(0, 144, 18):
        l.line(blend(wall, INK, 0.10), x, 0, x, 104)
    l.box(P('bark', 2), 0, 104, 143, 143, line=None).line(INK, 0, 104, 143, 104, width=2)
    if n == 0:
        # a table laid for one, and the soup is still hot
        l.box(P('red'), 24, 86, 120, 98).box(P('bark'), 32, 98, 40, 132).box(P('bark'), 104, 98, 112, 132).oval(P('white'), 50, 74, 94, 90).oval(P('orange'), 56, 76, 88, 84, line=None)
        for k in range(3):
            l.smooth(P('gray', 2), [(62 + k * 9, 70), (58 + k * 9, 58), (66 + k * 9, 48), (60 + k * 9, 34)], closed=False, width=2)
        l.line(P('gray'), 104, 84, 116, 62, width=3)
    elif n == 1:
        # somebody's bath: only a duck has come
        l.smooth(P('white'), [(16, 72), (128, 72), (120, 112), (100, 122), (44, 122), (24, 112)]).box(P('gold'), 34, 120, 44, 132).box(P('gold'), 100, 120, 110, 132)
        for i in range(12):
            l.oval(P('sky', 3), 22 + i * 8, 60 + (i * 7) % 10, 36 + i * 8, 76 + (i * 7) % 10)
        l.smooth(P('gold'), [(62, 62), (70, 48), (84, 50), (94, 58), (90, 68), (68, 70)]).oval(P('gold'), 58, 38, 74, 54).poly(P('orange'), 50, 46, 60, 44, 60, 50).oval(INK, 63, 43, 66, 47, line=None)
    elif n == 2:
        # a clock that has stopped, and a mouse hole
        l.box(P('bark'), 46, 14, 98, 120, width=2).oval(P('white'), 52, 20, 92, 60, width=2).line(INK, 72, 40, 72, 26, width=2).line(INK, 72, 40, 82, 44, width=2).box(P('night'), 58, 68, 86, 112).line(P('gold'), 72, 70, 78, 98, width=2).oval(P('gold'), 71, 94, 85, 108)
        l.oval(INK, 112, 92, 134, 124, line=None).box(P('bark', 2), 110, 105, 136, 124, line=None).oval(INK, 114, 90, 132, 112, line=None).box(INK, 114, 100, 132, 104, line=None)
    elif n == 3:
        # a bed that has been slept in, and slippers
        l.box(P('bark'), 14, 40, 22, 126).box(P('bark'), 122, 66, 130, 126).box(P('white'), 22, 82, 122, 106).smooth(P('sea'), [(48, 74), (84, 68), (122, 78), (122, 104), (48, 104)]).smooth(P('white'), [(24, 66), (48, 64), (50, 82), (24, 84)])
        for x in range(56, 120, 14):
            l.line(P('sky'), x, 74, x, 103, width=2)
        l.oval(P('red'), 40, 124, 58, 134).oval(P('red'), 62, 126, 80, 136)
    elif n == 4:
        # a cake as high as the room
        for k, (w, c) in enumerate(((104, 'rose'), (80, 'cream'), (56, 'rose'))):
            y = 104 - k * 26
            l.box(P(c), 72 - w // 2, y, 72 + w // 2, y + 26, width=2)
            for x in range(72 - w // 2 + 6, 72 + w // 2 - 4, 12):
                l.oval(P('white'), x - 5, y - 4, x + 7, y + 9)
        for k in range(3):
            l.box(P('sky'), 56 + k * 14, 34, 60 + k * 14, 50).oval(P('gold'), 55 + k * 14, 22, 61 + k * 14, 34)
        l.box(P('gray'), 12, 130, 132, 135)
    elif n == 5:
        # nothing but a broom, a pail, and a spider who keeps still
        l.line(P('bark'), 40, 20, 52, 104, width=5).poly(P('gold'), 40, 100, 66, 98, 72, 130, 40, 132).poly(P('gray'), 86, 90, 122, 90, 116, 130, 92, 130, width=2).arc(INK, 86, 74, 122, 106, 180, 360, width=2)
        l.line(INK, 104, 0, 104, 34).oval(INK, 98, 32, 110, 44, line=None)
        for k in range(4):
            l.line(INK, 100, 36 + k * 2, 90, 30 + k * 6).line(INK, 108, 36 + k * 2, 118, 30 + k * 6)
    elif n == 6:
        # dark, and in the dark two eyes
        l.box(P('night', 0), 0, 0, 143, 143, line=None)
        for x in (40, 92):
            l.poly(P('gold'), x - 14, 46, x, 36, x + 14, 46, x, 56).box(INK, x - 2, 40, x + 2, 52, line=None)
        for i in range(40):
            x, y = int(_hash(i, 5, 713) * 140), int(_hash(i, 6, 713) * 140)
            l.line(P('night', 1), x, y, x + 5, y + 9)
    else:
        # whoever was here has gone out
        l.box(P('violet', 3), 0, 0, 143, 103, line=None)
        for x in range(9, 144, 24):
            for y in range(12, 100, 24):
                l.oval(P('violet', 2), x, y, x + 5, y + 5, line=None)
        l.box(P('white', 1), 48, 26, 94, 62, line=P('gold', 0), width=3).line(INK, 71, 14, 71, 25)
    return printed(l.im, 740 + n * 2, 0.06)


@pic('entity/underbed/paper_behind')
def paper_behind():
    out = Image.new('RGBA', (W9 * 4, W9 * 2), CLEAR)
    for i in range(8):
        out.paste(behind(i), (i % 4 * W9, i // 4 * W9))
    return out


@pic('entity/underbed/paper_door')
def paper_door():
    l = Leaf(208, 192)
    l.box(P('leaf'), 0, 0, 207, 191, width=2)
    for x0 in (0, 104):
        l.box(P('leaf', 1), x0 + 12, 12, x0 + 91, 84, width=2).box(P('leaf', 1), x0 + 12, 98, x0 + 91, 178, width=2)
        l.oval(P('gold', 3), x0 + 26, 22, x0 + 77, 74, width=2)
        for k in range(8):
            a = k * math.pi / 4
            l.line(P('gold', 0), x0 + 52, 48, x0 + 52 + math.cos(a) * 24, 48 + math.sin(a) * 24, width=2)
        l.poly(P('leaf', 3), x0 + 52, 108, x0 + 78, 138, x0 + 52, 168, x0 + 26, 138)
    l.line(INK, 103, 0, 103, 191, width=2)
    l.oval(P('gold'), 88, 88, 100, 100).oval(P('gold'), 108, 88, 120, 100)
    # five places by the lintel, one for each of those who hide
    for k in range(5):
        l.oval(P('cream'), 62 + k * 18, 2, 72 + k * 18, 11)
    return printed(l.im, 760, 0.07)


# ================================================================== doors in the back of the wardrobe
@pic('entity/underbed/way_chalk')
def way_chalk():
    out = Image.new('RGBA', (256, 208), CLEAR)
    for home in (0, 1):
        l = Leaf(128, 208)
        c = (246, 240, 226, 255) if not home else (250, 214, 120, 255)
        def rough(*p, width=3, seed=1):
            q = [(p[i], p[i + 1]) for i in range(0, len(p), 2)]
            for a, b in zip(q, q[1:]):
                n = max(1, int(math.hypot(b[0] - a[0], b[1] - a[1])))
                for i in range(n):
                    t = i / n
                    x, y = a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t
                    x += (nz(i % 64, seed, 771, 9, 1) - 0.5) * 3.0
                    y += (nz(i % 64, seed, 772, 9, 1) - 0.5) * 3.0
                    for dx in range(width):
                        for dy in range(width):
                            if _hash(int(x + dx), int(y + dy), 773) > 0.26 and 0 <= x + dx < 128 and 0 <= y + dy < 208:
                                l.im.putpixel((int(x + dx), int(y + dy)), c)
        rough(8, 205, 9, 40, 14, 22, 30, 9, 64, 4, 98, 9, 114, 22, 119, 40, 119, 205, seed=3)
        rough(18, 205, 19, 44, 26, 28, 40, 18, 64, 14, 88, 18, 102, 28, 109, 44, 109, 205, width=2, seed=8)
        rough(20, 116, 108, 114, width=2, seed=12)
        for x in (40, 62, 86):
            rough(x, 118, x + 1, 204, width=1, seed=x)
        # a knob, rays round the face; and on the way home a little house
        for r in range(5):
            for k in range(26):
                a = k * math.pi / 13
                l.im.putpixel((int(98 + math.cos(a) * r), int(142 + math.sin(a) * r)), c)
        if home:
            rough(44, 196, 44, 168, 64, 150, 84, 168, 84, 196, 44, 196, width=2, seed=21)
            rough(58, 196, 58, 180, 70, 180, 70, 196, width=2, seed=22)
        else:
            for k in range(9):
                a = math.pi * (1.02 + k * 0.12)
                rough(64 + math.cos(a) * 34, 66 + math.sin(a) * 34, 64 + math.cos(a) * 42, 66 + math.sin(a) * 42, width=2, seed=30 + k)
        out.paste(l.im, (home * 128, 0))
    return out


def crayon(l, seed):
    """Wax on rough paper: it is not everywhere."""
    q = l.im.load()
    for y in range(l.h):
        for x in range(l.w):
            c = q[x, y]
            if c[3] and _hash(x, y, seed) > 0.80 and c[:3] != (246, 240, 226):
                q[x, y] = blend(c, (246, 240, 226, 255), 0.45)
    return l


@pic('entity/underbed/way_pictures')
def way_pictures():
    w, h = 116, 87
    out = Image.new('RGBA', (w * 5, h), CLEAR)
    K = {k: rgb(DYES[k][2]) for k in DYES}
    for n in range(5):
        l = Leaf(w, h, (246, 240, 226, 255))
        if n == 0:
            for y in range(56, 84, 5):
                l.line(K['blue'], *[v for x in range(4, 112, 6) for v in (x, y + (2 if x // 6 % 2 else -2))], width=2)
            l.poly(K['brown'], 24, 50, 92, 48, 80, 66, 38, 66, line=K['black'], width=2).line(K['brown'], 56, 50, 56, 12, width=3).poly((246, 240, 226, 255), 60, 14, 60, 44, 86, 44, line=K['black'], width=2).poly(K['red'], 56, 12, 40, 17, 56, 22, line=None).oval(K['yellow'], 94, 6, 110, 22, line=K['orange'], width=2)
            l.oval(K['black'], 66, 30, 74, 38, line=None)
        elif n == 1:
            l.box(K['blue'], 3, 3, w - 4, h - 4, line=None)
            for i in range(22):
                x, y = 6 + int(_hash(i, 1, 781) * 104), 6 + int(_hash(i, 2, 781) * 74)
                l.line(K['yellow'], x - 2, y, x + 2, y).line(K['yellow'], x, y - 2, x, y + 2)
            l.poly((246, 240, 226, 255), 48, 66, 46, 34, 58, 12, 70, 34, 68, 66, line=K['black'], width=2).poly(K['red'], 46, 34, 58, 12, 70, 34, line=K['black'], width=2).poly(K['red'], 48, 50, 34, 70, 48, 66, line=K['black']).poly(K['red'], 68, 50, 82, 70, 68, 66, line=K['black']).oval(K['light_blue'], 52, 38, 64, 50, line=K['black'], width=2).poly(K['orange'], 50, 68, 66, 68, 58, 84, line=None)
            l.oval(K['orange'], 88, 14, 104, 30, line=None).line(K['yellow'], 82, 26, 110, 18, width=2)
        elif n == 2:
            l.box(K['lime'], 3, 64, w - 4, h - 4, line=None)
            l.box(K['pink'], 30, 34, 86, 72, line=K['black'], width=2)
            for x in (24, 78):
                l.box(K['pink'], x, 24, x + 14, 72, line=K['black'], width=2).poly(K['purple'], x - 4, 24, x + 7, 6, x + 18, 24, line=K['black'], width=2)
            l.oval(K['brown'], 50, 48, 68, 76, line=K['black'], width=2).box(K['brown'], 50, 60, 68, 72, line=None).line(K['yellow'], 58, 34, 58, 18, width=2).poly(K['red'], 58, 18, 72, 22, 58, 27, line=None).oval(K['yellow'], 94, 8, 108, 22, line=None)
        elif n == 3:
            l.poly(K['brown'], 62, 70, 82, 26, 94, 26, 112, 70, line=K['black'], width=2).line(K['red'], 84, 26, 78, 48, width=4).line(K['red'], 90, 26, 96, 44, width=4)
            for k in range(3):
                l.oval(K['gray'], 80 + k * 6, 8 - k, 94 + k * 6, 20 - k, line=None)
            l.smooth(K['green'], [(8, 62), (22, 48), (40, 46), (48, 30), (50, 14), (62, 12), (64, 20), (56, 24), (54, 46), (46, 64), (24, 68)], line=K['black'], width=2).box(K['green'], 20, 62, 26, 78, line=K['black']).box(K['green'], 38, 62, 44, 78, line=K['black']).oval(K['black'], 56, 15, 59, 18, line=None)
            for y in (78, 82):
                l.line(K['lime'], 4, y, 112, y, width=3)
        else:
            l.poly(K['red'], 20, 38, 50, 12, 80, 38, line=K['black'], width=2).box(K['yellow'], 26, 38, 74, 72, line=K['black'], width=2).box(K['light_blue'], 34, 44, 48, 58, line=K['black'], width=2).box(K['brown'], 56, 48, 68, 72, line=K['black'], width=2).box(K['brown'], 62, 14, 69, 26, line=K['black'])
            l.smooth(K['gray'], [(66, 12), (70, 6), (80, 8), (88, 2)], closed=False, width=2)
            l.box(K['brown'], 92, 44, 97, 72, line=None).oval(K['green'], 82, 18, 108, 50, line=K['black'])
            for x, y in ((88, 26), (98, 32), (90, 40), (100, 42)):
                l.oval(K['red'], x, y, x + 5, y + 5, line=None)
            l.box(K['lime'], 3, 72, w - 4, h - 4, line=None).smooth(K['orange'], [(8, 76), (10, 66), (22, 66), (26, 76)], line=K['black']).poly(K['orange'], 9, 68, 10, 60, 14, 66, line=None).poly(K['orange'], 14, 66, 18, 60, 19, 68, line=None)
        crayon(l, 782 + n)
        # strips of tape hold it
        for x in (0, w - 16):
            for yy in range(7):
                for xx in range(16):
                    l.im.putpixel((x + xx, yy), blend(l.im.getpixel((x + xx, yy)), (240, 214, 140, 255), 0.62))
        out.paste(l.im, (n * w, 0))
    return out


# ================================================================== he who swims
@pic('entity/underbed/pike')
def pike():
    w, h = 384, 80
    img = Image.new('RGBA', (w, h), CLEAR)
    back, side, belly = tones('141c16', '1e2c20', '2c4230', '3e5a3c', '557650', n=11), tones('3a5238', '557048', '74905a', '98ae72', 'bcc894', n=11), tones('8a8c6a', 'b0ae86', 'd0ccaa', 'e8e4cc', n=9)
    q = img.load()
    for y in range(h):
        v = y / (h - 1.0)
        for x in range(w):
            u = x / (w - 1.0)
            n = nz(x % 128, y % 64, 791, 6, 4) - 0.5
            # rows of scales, each a little bow
            row = y // 4
            bow = ((x + (row % 2) * 3) % 6 - 2.5) ** 2 / 9.0 + (y % 4) / 4.0
            k = (0.12 if bow < 0.55 else -0.10 if bow > 1.25 else 0.0) if u > 0.22 else 0.0
            if v < 0.30:
                c = back[max(0, min(10, int((0.35 + v * 1.4 + n * 0.5 + k * 0.7) * 10)))]
            elif v < 0.74:
                c = side[max(0, min(10, int((0.12 + (v - 0.30) * 1.6 + n * 0.5 + k) * 10)))]
                # pale spots in rows down the flank, as pikes have
                for r in range(3):
                    cx = ((x + r * 7) // 15) * 15 + 7 - r * 7 + int(_hash((x + r * 7) // 15, r, 792) * 4)
                    cy = 30 + r * 11 + int(_hash((x + r * 7) // 15, r, 793) * 4)
                    if u > 0.24 and abs(x - cx) * 0.55 + abs(y - cy) < 2.9:
                        c = blend(c, rgb('dfe2a8'), 0.72)
            else:
                c = belly[max(0, min(8, int((0.40 + (v - 0.74) * 2.0 + n * 0.4 + k * 0.4) * 8)))]
            if u < 0.24:
                # the head is bare: bone under skin, and pores
                c = blend(c, back[4] if v < 0.5 else belly[4], 0.35)
                if _hash(x // 2, y // 2, 794) > 0.95 and v < 0.6:
                    c = blend(c, rgb('10160f'), 0.6)
            # the gill, a dark sickle with a pale edge
            g = 0.262 - (v - 0.5) ** 2 * 0.09
            if 0.24 < v < 0.96 and abs(u - g) < 0.004:
                c = rgb('121a14')
            elif 0.24 < v < 0.96 and 0.004 <= g - u < 0.010:
                c = blend(c, rgb('c8d09a'), 0.5)
            q[x, y] = c
    return img


@pic('entity/underbed/pike_fins')
def pike_fins():
    s = 128
    img = Image.new('RGBA', (s, s), CLEAR)
    r = tones('4a2a18', '6e4020', '945a2c', 'b87c40', 'd4a05c', n=9)
    def fin(x0, y0, x1, y1, edge):
        for y in range(y0, y1):
            for x in range(x0, x1):
                u, v = (x - x0) / (x1 - x0 - 1.0), (y - y0) / (y1 - y0 - 1.0)
                if not edge(u, v):
                    continue
                ray = (x - x0 + (y - y0) // 5) % 4
                k = 0.66 if ray == 0 else 0.40
                k += (nz(x, y, 795, 4, 4) - 0.5) * 0.4 - (0.22 if _hash(x // 3, y // 3, 796) > 0.80 else 0.0)
                img.putpixel((x, y), r[max(0, min(8, int(k * 8)))])
    fin(0, 0, 32, 46, lambda u, v: v > 0.10 + 0.12 * abs(math.sin(u * 9)) and u > 0.02 + 0.16 * (1 - v) and u < 1.0)
    fin(35, 0, 61, 44, lambda u, v: (u - 0.0) ** 2 * 0.9 + (v - 0.4) ** 2 * 2.2 < 0.95)
    fin(0, 51, 54, 95, lambda u, v: abs(v - 0.5) < 0.20 + 0.30 * u and u < 0.80 + 0.20 * abs(v - 0.5) * 2.0 - 0.04 * abs(math.sin(v * 22)))
    # an eye
    for y in range(0, 41):
        for x in range(66, 93):
            a, b = (x - 79) / 12.0, (y - 20) / 19.0
            q = a * a + b * b
            if q <= 1.0:
                slit = abs(a) < 0.20 and abs(b) < 0.72
                img.putpixel((x, y), rgb('0c0a10') if slit or q > 0.86 else rgb('fdf0a0') if q < 0.35 else rgb('e8bc3c') if q < 0.62 else rgb('b07c20'))
    img.putpixel((75, 12), rgb('ffffff')); img.putpixel((76, 12), rgb('ffffff')); img.putpixel((75, 13), rgb('ffffff'))
    # the inside of the mouth: black, without a gleam
    for y in range(100, 128):
        for x in range(0, 16):
            img.putpixel((x, y), rgb('08070b') if _hash(x, y, 797) > 0.3 else rgb('0d0b11'))
    # teeth: below long ones that lean back, above many short ones; each lightest at its root and never lined
    ivory = tones('8e8468', 'b4aa8a', 'd6ceb0', 'f0ebd6', 'fdfaf0', n=9)
    for x in range(64, 128):
        below = x < 96
        step = 8 if not below else 6
        k = (x - 64) % step
        long = (7 + (x // step * 5) % 6) if not below else (4 + (x // step * 7) % 5)
        for y in range(97, 111):
            t = (y - 97) / 13.0 if below else (110 - y) / 13.0
            deep = t * 13
            half = (step * 0.42) * (1.0 - deep / long)
            if deep < long and abs(k - step / 2.0 + 0.5 + deep * 0.12) <= max(0.45, half):
                img.putpixel((x, y), ivory[max(0, min(8, int(8 - deep / long * 6)))])
    return img


# ================================================================== he who comes with the thunder
@pic('entity/underbed/lug_coat')
def lug_coat():
    w, h = 432, 320
    img = Image.new('RGBA', (w, h), CLEAR)
    q = img.load()
    c = tones('0a0c14', '141824', '20263a', '323a54', '4e5a7c', '7e90b4', 'c0d4ee', n=17)
    for y in range(h):
        for x in range(w):
            part = 0 if x < 162 else 1 if x < 270 else 2
            x0, wide = ((0, 162), (162, 108), (270, 162))[part]
            u = (x - x0) / (wide - 1.0) * 2.0 - 1.0
            v = y / (h - 1.0)
            # heavy cloth that hangs: folds that widen downwards, and water that runs down them
            f = math.sin(u * 9.0 + math.sin(v * 3.0 + part) * 0.7) * (0.10 + 0.24 * v) + math.sin(u * 21.0 + v * 5.0) * 0.07
            k = 0.26 + f + (nz(x % 128, y % 128, 801, 3, 14) - 0.5) * 0.18 - abs(u) ** 3 * 0.14
            run = nz(x % 128, y % 128, 802, 1.2, 22)
            if run > 0.78:
                k += 0.26
            # the light comes from one side only, and lies along the edges
            k += max(0.0, u + 0.2) ** 4 * 0.5 if part == 0 else 0.0
            q[x, y] = c[max(0, min(16, int(k * 16)))]
    d = ImageDraw.Draw(img)
    # the front: two edges that do not quite meet, buttons as large as plates (one is missing), and pockets that are full
    for y in range(20, h):
        x = 86 + int(math.sin(y * 0.02) * 3)
        q[x, y] = c[1]; q[x + 1, y] = c[0]; q[x + 2, y] = c[9]
    for i, y in enumerate(range(52, 300, 52)):
        if i == 2:
            d.line((95, y, 99, y + 7), fill=c[8]); d.line((97, y, 95, y + 6), fill=c[7])
            continue
        d.ellipse((92, y - 7, 106, y + 7), fill=c[8], outline=c[1]); d.ellipse((95, y - 5, 102, y + 1), fill=c[11])
        for ox, oy in ((-2, -2), (3, -2), (-2, 3), (3, 3)):
            q[99 + ox, y + oy] = c[0]
    for x0 in (22, 118):
        d.rectangle((x0, 186, x0 + 34, 194), fill=c[7], outline=c[1]); d.line((x0, 195, x0, 226, x0 + 34, 226, x0 + 34, 195), fill=c[1])
        d.line((x0 + 1, 186, x0 + 33, 186), fill=c[12])
    # seams on the shoulders, and the hem, which is torn
    for y in range(h - 12, h):
        for x in range(w):
            if y - (h - 12) > 3 + _hash(x // 4, 0, 803) * 9:
                q[x, y] = CLEAR
    return img


@pic('entity/underbed/hush')
def hush():
    """She who is soft and says nothing: felt, cotton wool, and thread for her eyes. In the shadow it is blue, as snow is; where light falls it is almost warm."""
    w, h = 304, 152
    img = Image.new('RGBA', (w, h), CLEAR)
    q = img.load()
    c = tones('69718f', '8c94b0', 'b2b8cc', 'd2d6e2', 'e9e9ee', 'f7f4ef', 'fffdf8', n=21)
    def put(x, y, k):
        q[x, y] = c[max(0, min(20, int(k * 20 + 0.5)))]
    felt = lambda x, y, s: (nz(x % 128, y % 128, 901 + s, 2, 3) - 0.5) * 0.10 + (nz(x % 128, y % 128, 902 + s, 9, 11) - 0.5) * 0.09
    # ---- the shirt: folds that begin at the breast and widen to the hem; before is in the middle
    for y in range(96):
        v = y / 95.0
        for x in range(176):
            u = x / 176.0 * 2.0 * math.pi
            f = math.sin(u * 7.0 + math.sin(v * 2.4) * 0.7) * (0.02 + 0.15 * v) + math.sin(u * 17.0 + v * 4.0) * (0.01 + 0.05 * v)
            k = 0.80 + f + felt(x, y, 0) - 0.10 * v
            k -= max(0.0, 0.20 - v) * 1.3
            put(x, y, k)
    # stitched round the hem, in a thread that hardly shows: the sign for a rest, over and over
    rest = ('..x..', '...x.', '..xx.', '.xx..', '.xx..', '..xx.', '...x.', '.xxx.', 'x..x.', 'x....', '.x...')
    thread, under = rgb('8ea6d2'), rgb('6f86b6')
    for i in range(8):
        for r, row in enumerate(rest):
            for t, ch in enumerate(row):
                if ch == 'x':
                    x, y = 8 + i * 22 + t, 68 + r + (i % 2)
                    q[x, y] = thread if (r + t) % 2 else under
    for x in range(176):
        # two running stitches, and below them the hem: it is teased out into wool
        if x % 6 < 4:
            q[x, 64] = q[x, 84] = rgb('b9c6e2')
        ends = 89 + int(nz(x % 128, 5, 904, 2, 9) * 7.5 + _hash(x, 1, 905) * 2.4)
        for y in range(86, 96):
            if y > ends:
                q[x, y] = CLEAR
            elif y > 87:
                put(x, y, 0.84 + (_hash(x, y, 906) - 0.5) * 0.34)
    # ---- the shawl: cotton wool, tuft beside tuft; its edges are light
    for y in range(96):
        v = y / 95.0
        for x in range(128):
            u = x / 127.0
            row = y // 7
            a, b = (x + (row % 2) * 5) % 10 - 4.5, y % 7 - 3.0
            tuft = 1.0 - min(1.0, math.hypot(a / 5.6, b / 4.4))
            k = 0.60 + tuft * 0.34 + felt(x, y, 3) - 0.16 * math.sin(math.pi * u) * v
            edge = min(x, 127 - x)
            if edge < 9:
                k = 0.92 + (_hash(x, y, 907) - 0.5) * 0.20 - (0.12 if edge == 8 else 0.0)
                if edge < 1 + nz(y % 128, 9 if x < 64 else 21, 908, 3, 9) * 4.2:
                    q[x + 176, y] = CLEAR
                    continue
            if y > 87 + nz(x % 128, 33, 909, 4, 9) * 7.0:
                q[x + 176, y] = CLEAR
                continue
            put(x + 176, y, k)
    # ---- the head: before is in the middle of it
    for y in range(48):
        b = (y - 23.5) / 24.0
        for x in range(120):
            a = (x - 59.5) / 60.0
            k = 0.90 + felt(x, y + 40, 5) * 0.55 - max(0.0, b) ** 2 * 0.12 - max(0.0, abs(a) - 0.25) * 0.55 - max(0.0, -b - 0.45) * 0.5
            put(x, y + 96, k)
    def soft(cx, cy, r, colour, much):
        for y in range(int(cy - r) - 1, int(cy + r) + 2):
            for x in range(int(cx - r * 1.3) - 1, int(cx + r * 1.3) + 2):
                t = 1.0 - math.hypot((x - cx) / 1.3, y - cy) / r
                if t > 0 and q[x, y][3]:
                    q[x, y] = blend(q[x, y], rgb(colour), min(1.0, t * 1.4) * much)
    lash, lid = rgb('4c587e'), rgb('7d88aa')
    for s in (-1, 1):
        ex, ey = 59.5 + s * 9.5, 121
        soft(ex, ey - 1, 5.0, 'c6cbde', 0.45)
        # the lid, a bow that hangs down, and five lashes of thread
        for t in range(-5, 6):
            y = ey + int(round(2.2 - t * t * 0.10))
            q[int(round(ex + t * 0.95)), y] = lash
            if abs(t) < 5:
                q[int(round(ex + t * 0.95)), y - 1] = lid if t % 2 else lash
        for t in (-4, -2, 0, 2, 4):
            x0, y0 = ex + t * 0.95, ey + round(2.2 - t * t * 0.10)
            for d in range(1, 4 if abs(t) < 4 else 3):
                q[int(round(x0 + t * 0.16 * d)), int(y0 + d)] = lash
        for t in range(-4, 4):
            q[int(ex + t), ey - 9 + (1 if abs(t + 0.5) > 3 else 0)] = blend(q[int(ex + t), ey - 9], rgb('9aa4c0'), 0.55)
        soft(59.5 + s * 15.5, 129, 4.6, 'f0aebb', 0.75)
    # a nose, no more than a light and a shadow; and under it nothing at all, very smooth
    for x, y, k in ((59, 124, 1.0), (60, 124, 1.0), (59, 125, 1.0), (60, 125, 0.96), (58, 126, 0.80), (59, 126, 0.86), (60, 126, 0.84), (61, 126, 0.78)):
        put(x, y, k)
    soft(59.5, 132, 5.5, 'fffdf8', 0.7)
    # ---- a sleeve, and its cuff; a hand
    for y in range(56):
        v = y / 55.0
        for x in range(40):
            u = x / 40.0 * 2.0 * math.pi
            k = 0.78 + math.sin(u * 3.0 + v * 5.0) * 0.07 * (0.4 + v) + math.sin(v * 19.0 + math.sin(u) * 1.6) * 0.05 + felt(x, y + 9, 7)
            if v > 0.72:
                k = 0.92 + (_hash(x, y, 911) - 0.5) * 0.22
            put(x + 120, y + 96, k)
    for y in range(32):
        for x in range(32):
            put(x + 160, y + 96, 0.88 + felt(x, y, 9) * 0.6 - y / 32.0 * 0.10)
    # ---- flakes: three of them
    for i in range(3):
        for y in range(10):
            for x in range(10):
                r = math.hypot(x - 4.5, y - 4.5) + (nz(x + i * 11, y, 912, 2, 2) - 0.5) * 3.4
                if r < 4.0:
                    put(196 + i * 12 + x, 98 + y, 0.98 - r * 0.06)
    return img


@pic('entity/underbed/lug_face')
def lug_face():
    img = Image.new('RGBA', (192, 96), CLEAR)
    q = img.load()
    d = ImageDraw.Draw(img)
    # in the hood it is dark. There is a face there, broad and pale, and only its lower half gets any light
    for y in range(96):
        for x in range(96):
            a, b = (x - 47.5) / 47.5, (y - 48) / 48.0
            if a * a * 0.96 + b * b * 0.92 < 1.0:
                q[x, y] = rgb('05050a')
    skin = tones('10131e', '262c3e', '4a5470', '7c8cac', 'b4c8e2', 'e8f4ff', n=13)
    for y in range(18, 90):
        for x in range(8, 88):
            a, b = (x - 47.5) / (33.0 + (y - 18) * 0.08), (y - 56) / 36.0
            r = a * a + b * b
            if r < 1.0:
                k = 0.20 + max(0.0, b + 0.35) * 0.42 + (1.0 - r) * 0.16 + (nz(x, y, 804, 5, 5) - 0.5) * 0.18 + a * 0.10
                k -= 0.30 * math.exp(-((y - 40) / 7.0) ** 2)
                q[x, y] = skin[max(0, min(12, int(k * 12)))]
    # small round eyes, far apart: they are the brightest of all
    for cx in (31, 65):
        for y in range(33, 48):
            for x in range(cx - 7, cx + 8):
                r = math.hypot(x - cx, (y - 40) * 1.05)
                if r < 6.6:
                    q[x, y] = rgb('ffffff') if r < 3.6 else rgb('dcecff') if r < 5.2 else rgb('06060c')
        q[cx, 40] = q[cx + 1, 40] = q[cx, 41] = q[cx + 1, 41] = rgb('06060c')
    # a wide mouth, black, and teeth like a fence, whole from one end to the other
    for x in range(20, 77):
        t = (x - 48) / 28.0
        top, low = 61 - t * t * 5.0, 77 - t * t * 11.0
        for y in range(int(top), int(low) + 1):
            q[x, y] = rgb('050409')
        mid = (top + low) / 2.0
        for y in range(int(top), int(low) + 1):
            up = y < mid
            k = (x + (0 if up else 3)) % 7
            if k == 0 or abs(y - mid) < 0.8:
                continue
            s = (y - top) / max(1.0, mid - top) if up else (low - y) / max(1.0, low - mid)
            if s < 0.92 - abs(t) * 0.3:
                g = 1.0 - s * 0.55 - abs(t) * 0.25
                q[x, y] = (int(232 * g + 14), int(240 * g + 12), int(248 * g + 6), 255)
    # a hand: four thick fingers and a thumb, wet
    def part(pts, seed):
        m = Image.new('L', (96, 96), 0)
        ImageDraw.Draw(m).polygon(pts, fill=255)
        px = m.load()
        for y in range(96):
            for x in range(96):
                if px[x, y]:
                    n = 0
                    for ox, oy in ((1, 0), (-1, 0), (0, 1), (0, -1), (2, 0), (-2, 0)):
                        n += 0 if 0 <= x + ox < 96 and 0 <= y + oy < 96 and px[x + ox, y + oy] else 1
                    k = 0.66 - n * 0.16 + (nz(x, y, seed, 6, 6) - 0.5) * 0.25 + (x - 48) * 0.004
                    q[96 + x, y] = skin[max(0, min(12, int(k * 12)))]
    part([(18, 0), (78, 0), (84, 34), (72, 48), (24, 48), (12, 34)], 805)
    for i, (x0, x1, lo) in enumerate(((14, 29, 84), (30, 46, 94), (48, 63, 92), (65, 79, 80))):
        part([(x0, 40), (x1, 40), (x1 + 1, lo - 8), (x1 - 4, lo), (x0 + 4, lo), (x0 - 1, lo - 8)], 806 + i)
        for x in range(x0 + 3, x1 - 2):
            for y in range(lo - 9, lo - 2):
                q[96 + x, y] = skin[2] if y > lo - 7 else skin[3]
    part([(80, 14), (92, 26), (95, 48), (88, 54), (80, 40), (74, 26)], 811)
    return img


# ================================================================== small things that go by
@pic('entity/underbed/notes')
def notes():
    img = Image.new('RGBA', (64, 16), CLEAR)
    shapes = (["......kk", "......kkk", "......k.kk", "......k..k", "......k...", "......k...", "..kkk.k...", ".kkkkkk...", ".kkkkkk...", "..kkkk...."], ["..kkkkkkkk", "..kkkkkkkk", "..k......k", "..k......k", "..k......k", "..k......k", ".kk.....kk", "kkk....kkk", "kkk....kkk", ".k......k."],
              ["......k..", "......k..", "......k..", "......k..", "......k..", "......k..", "..kkk.k..", ".kkkkkk..", ".kkkkkk..", "..kkkk..."], ["....kk...", "...k..k..", "...k..k..", "....kk...", "...kk....", "..k.kk...", ".k..k.k..", ".k..k..k.", "..k.k.k..", "....k....", "..kkk....", "...k....."])
    for i, rows in enumerate(shapes):
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                if c == 'k':
                    img.putpixel((i * 16 + 3 + x, 2 + y), (255, 250, 232, 255))
    return img


@pic('entity/underbed/swirl')
def swirl():
    s = 48
    img = Image.new('RGBA', (s, s), CLEAR)
    for y in range(s):
        for x in range(s):
            a, b = x - s / 2 + 0.5, y - s / 2 + 0.5
            r, t = math.hypot(a, b), math.atan2(b, a)
            k = math.sin(t * 3.0 + r * 0.62)
            if r < s / 2 - 1 and k > 0.15 and r > 5:
                img.putpixel((x, y), (232, 248, 255, int(210 * (1.0 - r / (s / 2)) ** 0.6 * min(1.0, (k - 0.15) * 2.4))))
    return img


@pic('entity/underbed/stream')
def stream():
    img = Image.new('RGBA', (16, 64), CLEAR)
    for y in range(64):
        for x in range(16):
            v = nz(x, y % 64, 821, 1.6, 12)
            e = 1.0 - abs(x - 7.5) / 8.0
            img.putpixel((x, y), tuple(int(c * (0.80 + v * 0.3)) if int(c * (0.80 + v * 0.3)) < 256 else 255 for c in (206, 232, 246)) + (int(230 * min(1.0, e * 2.6) * (0.62 + 0.38 * v)),))
    return img


# ================================================================== out of the windows
def view(kind):
    w, h = 320, 96
    img = Image.new('RGBA', (w, h), CLEAR)
    d = ImageDraw.Draw(img)
    a, b, c = {'pirates': ('1a2440', '26365c', '3c5480'), 'space': ('16162a', '22223e', '34345a'), 'castle': ('1c2438', '2a3650', '40506e'), 'dinos': ('142420', '1e362e', '2e5042'), 'dacha': ('1c2222', '2a3432', '40504a')}[kind]
    a, b, c = rgb(a), rgb(b), rgb(c)
    lamp = rgb('fbd488')
    def hills(y0, amp, col, seed):
        for x in range(w):
            y = y0 + math.sin(x * 0.021 + seed) * amp + math.sin(x * 0.055 + seed * 2.0) * amp * 0.35
            d.line((x, y, x, h), fill=col)
    if kind == 'pirates':
        d.rectangle((0, 58, w, h), fill=b)
        for i in range(60):
            x, y = int(_hash(i, 1, 831) * w), 60 + int(_hash(i, 2, 831) * 34)
            d.line((x, y, x + 5 + int(_hash(i, 3, 831) * 9), y), fill=c)
        d.polygon([(214, 60), (226, 44), (262, 40), (290, 60)], fill=a)
        d.rectangle((240, 12, 248, 44), fill=a); d.rectangle((237, 6, 251, 13), fill=a); d.rectangle((240, 7, 248, 12), fill=lamp)
        d.polygon([(60, 58), (66, 64), (104, 64), (112, 56), (100, 59), (68, 59)], fill=a); d.line((84, 58, 84, 26), fill=a, width=2); d.polygon([(86, 28), (86, 54), (106, 54)], fill=c); d.polygon([(82, 32), (82, 54), (66, 54)], fill=c)
    elif kind == 'space':
        x = 0
        i = 0
        while x < w:
            bw, bh = 14 + int(_hash(i, 1, 832) * 22), 26 + int(_hash(i, 2, 832) * 58)
            col = a if i % 2 else b
            d.rectangle((x, h - bh, x + bw, h), fill=col)
            for wy in range(h - bh + 4, h - 2, 6):
                for wx in range(x + 3, x + bw - 3, 5):
                    if _hash(wx, wy, 833) > 0.66:
                        d.rectangle((wx, wy, wx + 1, wy + 2), fill=lamp)
            x += bw + 1
            i += 1
        d.line((150, 40, 150, 4), fill=a, width=2); d.ellipse((147, 2, 153, 8), fill=rgb('d84a3a'))
    elif kind == 'castle':
        hills(56, 8, c, 1.0); hills(70, 7, b, 2.4)
        for x, ww, hh in ((120, 10, 44), (134, 22, 30), (160, 10, 52), (174, 14, 26)):
            d.rectangle((x, 64 - hh, x + ww, 74), fill=a); d.polygon([(x - 3, 64 - hh), (x + ww / 2, 48 - hh), (x + ww + 3, 64 - hh)], fill=a)
            d.rectangle((x + ww // 2 - 1, 72 - hh, x + ww // 2 + 1, 77 - hh), fill=lamp)
        hills(84, 4, a, 4.0)
    elif kind == 'dinos':
        hills(48, 10, c, 0.4)
        for layer, col, base in ((0, b, 60), (1, a, 74)):
            for i in range(30):
                x, hh = int(_hash(i, layer, 834) * w), 24 + int(_hash(i, layer + 5, 834) * 26)
                for k in range(5):
                    d.polygon([(x - 11 + k * 2, base + 22 - k * hh / 5.0), (x + 11 - k * 2, base + 22 - k * hh / 5.0), (x, base + 10 - (k + 1) * hh / 5.0)], fill=col)
        d.rectangle((0, 90, w, h), fill=a)
    else:
        hills(58, 5, c, 2.0)
        for i in range(9):
            x = 20 + i * 36 + int(_hash(i, 1, 835) * 14)
            d.rectangle((x, 56, x + 4, 84), fill=a); d.ellipse((x - 14, 28 + i % 3 * 5, x + 18, 64), fill=b if i % 2 else a)
            for k in range(6):
                d.point((x - 10 + int(_hash(i, k, 836) * 24), 36 + int(_hash(i, k + 9, 836) * 22)), fill=rgb('c85a48'))
        for x in range(0, w, 9):
            d.polygon([(x, 92), (x, 72), (x + 3, 68), (x + 6, 72), (x + 6, 92)], fill=a)
        d.rectangle((0, 76, w, 78), fill=a); d.rectangle((0, 86, w, h), fill=a)
        d.polygon([(214, 60), (240, 40), (266, 60)], fill=a); d.rectangle((218, 60, 262, 84), fill=a); d.rectangle((226, 66, 234, 74), fill=lamp)
    return img


for _k in ('pirates', 'space', 'castle', 'dinos', 'dacha'):
    MADE[f'environment/bed_view_{_k}'] = (lambda k=_k: view(k))


@pic('environment/bed_rain')
def rain():
    s = 64
    img = Image.new('RGBA', (s, s), CLEAR)
    for i in range(34):
        x, y, n = int(_hash(i, 1, 841) * s), int(_hash(i, 2, 841) * s), 8 + int(_hash(i, 3, 841) * 14)
        for k in range(n):
            img.putpixel(((x + k // 7) % s, (y + k) % s), (186, 208, 236, int(60 + 150 * k / n)))
    return img


# ================================================================== what comes over one's sight on the way
@pic('gui/bed_coats')
def coats():
    """The hems of coats one pushes through: three of them, wool, one with fur."""
    w, h = 256, 64
    img = Image.new('RGBA', (w, h), CLEAR)
    cloth = [tones(*DYES[c], n=11) for c in ('brown', 'blue', 'red', 'gray')]
    for x in range(w):
        i = x // 64
        low = 46 + math.sin(x * 0.10) * 4 + math.sin(x * 0.031 + 1.0) * 6 + (x % 64 - 32) ** 2 * -0.006
        for y in range(h):
            if y > low:
                break
            fold = math.sin(x * 0.42 + math.sin(y * 0.05) * 1.2) * 0.16
            seam = x % 64 in (0, 1)
            k = 0.30 + fold + (nz(x, y, 851, 2, 2) - 0.5) * 0.18 + (y / h) * 0.10
            if seam:
                img.putpixel((x, y), rgb('05040a'))
            elif i == 1 and y > low - 13:
                img.putpixel((x, y), tones(*DYES['white'], n=11)[max(0, min(10, int((0.45 + (nz(x, y, 852, 1.6, 4) - 0.5) * 0.9) * 10)))])
            else:
                c = cloth[i][max(0, min(10, int(k * 10)))]
                img.putpixel((x, y), blend(c, rgb('ffffff'), 0.10) if low - 4 < y <= low - 3 else blend(c, rgb('05040a'), max(0.0, 0.75 - y / 26.0)))
    return img


@pic('gui/bed_leaf')
def leaf():
    """The lower edge of a page as it is turned: print, a number, and the shadow under it."""
    w, h = 256, 64
    r = tones('d6c298', 'e6d6b0', 'f1e6cc', 'f8f0dc', n=9)
    img = Image.new('RGBA', (w, h), CLEAR)
    for x in range(w):
        low = 50 + math.sin(x * 0.0246) * 4
        for y in range(h):
            if y <= low:
                k = 0.72 + (nz(x, y, 853, 5, 5) - 0.5) * 0.16 - max(0.0, (y - low + 10) / 10.0) * 0.45
                img.putpixel((x, y), r[max(0, min(8, int(k * 8)))])
            elif y <= low + 6:
                img.putpixel((x, y), (30, 22, 16, int(130 * (1.0 - (y - low) / 6.0))))
    ink = rgb('5a4a44')
    for y in (8, 15, 22, 29):
        x = 14
        while x < w - 16:
            n = 2 + int(_hash(x, y, 854) * 6)
            for k in range(n):
                if x + k < w - 14:
                    img.putpixel((x + k, y), ink)
                    if _hash(x + k, y, 855) > 0.62:
                        img.putpixel((x + k, y + (1 if _hash(x + k, y, 856) > 0.5 else -1)), ink)
            x += n + 2
    for k, row in enumerate(("kk.kkk.k", ".k...k.k", ".k..k..k", ".k.k...k", "kkkk...k")):
        for j, c in enumerate(row):
            if c == 'k':
                img.putpixel((124 + j, 38 + k), ink)
    return img


def main(argv):
    n = 0
    for path, f in MADE.items():
        if argv and not any(a in path for a in argv):
            continue
        save(f(), path + '.png')
        n += 1
    print(n, 'large pictures of other rooms and books')


if __name__ == '__main__':
    main(sys.argv[1:])
