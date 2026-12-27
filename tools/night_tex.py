"""What borrowed night is kept in and held by: a bottle with some of it inside, and the nails the moon can hang from, whole and driven into the ground.
python3 tools/night_tex.py   (item/night_vial, item/<grade>_nail, block/nail_<grade>, block/nail_sleepless_eye, block/nail_thread, block/nail_cracks; the models are in night_data.py)"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import OUT, rgb, save
from skin import _hash

CLEAR = (0, 0, 0, 0)
T = lambda *c: [rgb(x) for x in c]
# from the dark to the light, eight tones each
METAL = {
    'bad': T('130e1e', '221934', '33274d', '483a69', '624f8a', '806cab', 'a593cc', 'd4c8ec'),                      # iron a nightmare has slept upon
    'midnight': T('08070e', '12111c', '1f1e2d', '303044', '464760', '62647f', '8c8fa8', 'c4c8d8'),                 # black steel
    'eater': T('4a3a22', '6e5a37', '97814f', 'baa66f', 'd5c593', 'e9deb6', 'f7f1d8', 'fffdf2'),                    # a tooth
    'sleepless': T('2b3044', '444b64', '636c88', '8590ad', 'a7b2cd', 'c6d0e6', 'e0e8f6', 'fafcff'),                # the dust of a moth's wing, pressed
    'double': T('141c2c', '2c3c54', '52698a', '84a0bc', 'b4cadc', 'dbe8f2', 'f6fbff', 'ffffff'),                   # steel as bright as a mirror
    'cockerel': T('3a1a12', '5e2c1c', '884428', 'b06238', 'cc8450', 'e2a670', 'f2ca9a', 'fff0d6'),                 # copper that has stood on a roof
    'thirteenth': T('3a1e08', '603a0e', '8a5c18', 'b48228', 'd6a83e', 'ecca66', 'fbe79c', 'fffadc'),               # the brass of the hotel
}
NEEDLE = T('262a36', '474d5e', '6f7789', '9aa2b2', 'c2c9d5', 'e2e7ee', 'f8fafd', 'ffffff')
PLASTIC = T('3e0410', '6c0a1a', '9c1424', 'c92430', 'e6464a', 'f57874', 'ffb6ae', 'fff0ec')                       # red, and as shiny as a boiled sweet
ENAMEL = T('8f8a94', 'bdb9c0', 'dcd9dc', 'f3f1ef', 'ffffff')
INK = T('1c1420', '5a1420', 'a01c26')
THREAD = T('7f9ed6', 'b4cdf3', 'e4f0ff', 'ffffff')
MOON = T('b98f3e', 'e8c56c', 'fbe9ad', 'fffbe6')
WAX = T('8a7349', 'c4ab73', 'ead9a8', 'fff6d9')
GOLD = T('6d3f10', 'b06c1a', 'e3a02f', 'ffd76e')
GUM = T('241143', '402273', '5f3aa3', '8a63d0')
EYE = T('1a0e06', '7a4310', 'd98a22', 'ffd873')
COMB = T('5a0c14', '941a20', 'c8302c', 'e85c4a')
RUST = T('2c6656', '4a9680', '7cc4a8')                                                                              # what rain makes of copper


def rows(text, pal, w=16, h=16):
    img = Image.new('RGBA', (w, h), CLEAR)
    for y, r in enumerate(text.strip('\n').split('\n')):
        for x, c in enumerate(r):
            if c != '.':
                img.putpixel((x, y), pal[c])
    return img


def night_vial():
    """A bottle, glass all the way round it from the lip to the foot, and in it a piece of sky: dark in the neck, with the last light at the bottom, a few stars and the horns of a moon."""
    glass = T('3f679b', '5f8dbf', '8fb8dd', 'b9d8f0', 'e6f4fd')
    cork = T('4a2a12', '6e4020', 'a26a37', 'd09a5c')
    sky = T('0e0f2a', '14163a', '1c1f4e', '292c68', '3c3b82', '57499a')
    img = Image.new('RGBA', (16, 16), CLEAR)
    inside = {5: (7, 8), 6: (7, 8), 7: (6, 9), 8: (4, 11), 9: (3, 12), 10: (3, 12), 11: (3, 12), 12: (3, 12), 13: (4, 11)}
    cells = {(x, y) for y, (l, r) in inside.items() for x in range(l, r + 1)}
    for x, y in cells:
        k = max(0.0, (y - 6) / 7.0) * (len(sky) - 1)
        img.putpixel((x, y), sky[min(len(sky) - 1, int(k + _hash(x, y, 5) * 0.6))])
    # the glass: whatever lies against the sky and is not sky, light where the light comes from
    for x, y in {(x + dx, y + dy) for x, y in cells for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))} - cells:
        img.putpixel((x, y), glass[max(0, min(4, int(round(3.9 - (x - 2) * 0.21 - max(0, y - 9) * 0.40))))])
    for x, c in zip(range(5, 11), (3, 4, 4, 3, 2, 1)):
        img.putpixel((x, 4), glass[c])
    for y in (1, 2, 3):
        for x, c in zip(range(6, 10), (1, 3, 2, 0) if y > 1 else (1, 2, 1, 0)):
            img.putpixel((x, y), cork[c])
    # a light on the shoulder, and its answer below on the other side
    img.putpixel((4, 9), glass[4])
    img.putpixel((4, 10), glass[2])
    img.putpixel((11, 13), rgb('7a78c8'))
    for x, y, c in ((9, 8, 'fff6cf'), (8, 9, 'fff6cf'), (8, 10, 'ffe9a4'), (8, 11, 'f6d484'), (9, 12, 'e3b765'), (10, 12, 'c99a55')):
        img.putpixel((x, y), rgb(c))
    for x, y, c in ((6, 9, 'aab4f2'), (11, 9, 'dfe4ff'), (5, 12, '9aa6f2'), (12, 11, 'fff6cf')):
        img.putpixel((x, y), rgb(c))
    return img


def nail_item(grade):
    """The nail as it lies in the hand: its point to the ground, its flat head up, and a loose end of thread about its neck."""
    m = METAL[grade]
    img = Image.new('RGBA', (16, 16), CLEAR)
    r2 = math.sqrt(0.5)
    neck, top = 11.4, 16.6
    # the one from a bad dream has been pulled out of something before, and is no longer straight
    bend = (lambda u: 0.85 * math.sin(u / neck * math.pi * 1.6)) if grade == 'bad' else (lambda u: 0.0)
    part = {}
    for y in range(16):
        for x in range(16):
            u, v = ((x + 0.5 - 1.2) + (14.8 - y - 0.5)) * r2, ((x + 0.5 - 1.2) - (14.8 - y - 0.5)) * r2
            if 0 <= u < neck + 0.4:
                w = v - bend(u)
                half = 0.62 + 1.05 * min(1.0, u / 7.5)
                if abs(w) <= half:
                    part[x, y] = ('s', w / half, u / neck)
            if neck <= u <= top:
                k = (u - neck) / (top - neck)
                half = 4.9 if k < 0.42 else 4.9 * math.sqrt(max(0.0, 1.0 - ((k - 0.42) / 0.60) ** 2))
                if abs(v) <= half:
                    part[x, y] = ('r' if k < 0.42 else 'c', v / max(0.5, half), k)
    for (x, y), (what, w, k) in part.items():
        if what == 's':
            v = 4.6 - 2.6 * w - (1 - k) * 0.7 + (_hash(x, y, 7) - 0.5) * 0.7
        elif what == 'r':
            v = 4.7 - 2.7 * w + (0.6 if k > 0.2 else -1.4)
        else:
            v = 6.2 - 2.9 * max(0.0, w + 0.25) - (0.9 if k > 0.86 and w > 0 else 0.0) + (_hash(x, y, 9) - 0.5) * 0.6
        img.putpixel((x, y), m[max(0, min(7, int(round(v))))])
    head = {p for p, q in part.items() if q[0] != 's'}
    crown = {p: q for p, q in part.items() if q[0] == 'c'}
    if grade == 'eater':
        for p, (what, w, k) in part.items():
            if what == 'r':
                img.putpixel(p, GOLD[max(0, min(3, int(round(2.0 - 1.6 * w + (0.5 if k > 0.2 else -0.9)))))])
            elif what == 'c':
                img.putpixel(p, GUM[max(0, min(3, int(round(2.3 - 1.8 * w + (_hash(p[0], p[1], 13) - 0.5) * 0.6))))])
    if grade == 'midnight':
        # a candle has burnt down on it: wax over the crown, and one run of it down the neck
        for p, (what, w, k) in crown.items():
            img.putpixel(p, WAX[max(0, min(3, int(round(2.7 - 1.7 * max(0.0, w + 0.2)))))])
        for (x, y), c in (((8, 4), 2), ((7, 4), 3), ((7, 5), 2), ((12, 8), 0), ((12, 9), 0)):
            if (x, y) in part or (x, y) in ((7, 5), (12, 9)):
                img.putpixel((x, y), WAX[c])
        for (x, y), c in (((12, 2), 3), ((13, 1), 2)):
            img.putpixel((x, y), GOLD[c])
    if grade == 'double':
        # the other head: a little lower down, and just as good
        for y in range(16):
            for x in range(16):
                u, v = ((x + 0.5 - 1.2) + (14.8 - y - 0.5)) * r2, ((x + 0.5 - 1.2) - (14.8 - y - 0.5)) * r2
                if neck - 4.9 <= u < neck - 2.5 and abs(v) <= 4.4:
                    k = (u - neck + 4.9) / 2.4
                    img.putpixel((x, y), m[max(0, min(7, int(round((1.6 if k < 0.45 else 5.0) - 1.7 * v / 4.4))))])
        for p, (what, w, k) in crown.items():
            # what shines in a mirror: a band of light across it, and beside that a dark one
            t = p[0] - p[1]
            if t in (8, 9):
                img.putpixel(p, m[7])
            elif t in (6, 11):
                img.putpixel(p, m[2 if t == 11 else 3])
    if grade == 'cockerel':
        # a comb along the crown, a beak at the side, an eye; and green where the rain has run
        for (x, y), c in (((9, 0), 2), ((10, 0), 3), ((9, 1), 1), ((10, 1), 2), ((11, 1), 3), ((12, 2), 3), ((11, 2), 2), ((13, 3), 3), ((13, 4), 2), ((12, 3), 1), ((14, 5), 3), ((14, 6), 2), ((15, 6), 1), ((13, 5), 1)):
            img.putpixel((x, y), COMB[c])
        for (x, y), c in (((6, 1), 3), ((5, 1), 2), ((6, 2), 2), ((5, 2), 1), ((7, 2), 3)):
            img.putpixel((x, y), GOLD[c])
        for x, y in ((9, 4), (10, 4), (9, 5)):
            img.putpixel((x, y), rgb('140c12') if (x, y) != (10, 4) else rgb('fff6d9'))
        for (x, y), c in (((5, 9), 1), ((4, 10), 0), ((5, 10), 1), ((3, 12), 1)):
            if part.get((x, y), ('',))[0] == 's':
                img.putpixel((x, y), RUST[c])
    if grade == 'thirteenth':
        for p, (what, w, k) in crown.items():
            img.putpixel(p, ENAMEL[max(0, min(4, int(round(3.4 - 1.6 * max(0.0, w)))))])
        for (x, y), c in (((9, 3), 0), ((10, 4), 0), ((11, 3), 2), ((12, 4), 2), ((11, 5), 2), ((12, 6), 2)):
            if (x, y) in crown:
                img.putpixel((x, y), INK[c])
    if grade == 'sleepless':
        # an eye, in the side of its head
        for (x, y), c in (((9, 4), 2), ((10, 5), 3), ((11, 6), 1), ((10, 4), 3), ((11, 5), 0), ((12, 5), 2), ((11, 4), 2), ((12, 6), 1)):
            img.putpixel((x, y), EYE[c])
        img.putpixel((11, 5), rgb('0b0710'))
    # the thread: two turns about the neck, and its loose end
    for x, y, c in ((7, 6, 3), (8, 7, 2), (9, 8, 1), (6, 7, 2), (7, 8, 3), (8, 9, 0), (9, 10, 2), (10, 11, 3), (11, 11, 2), (12, 10, 1), (13, 11, 2), (13, 12, 1), (12, 13, 2)):
        img.putpixel((x, y), THREAD[c])
    return img


def pin_item():
    """A drawing pin such as no office has seen: a red head as wide as a plate, and a needle under it."""
    img = Image.new('RGBA', (16, 16), CLEAR)
    r2 = math.sqrt(0.5)
    for y in range(16):
        for x in range(16):
            u, v = ((x + 0.5 - 1.0) + (15.0 - y - 0.5)) * r2, ((x + 0.5 - 1.0) - (15.0 - y - 0.5)) * r2
            if 0 <= u < 11.0 and abs(v) <= 0.45 + 0.42 * min(1.0, u / 4.0):
                img.putpixel((x, y), NEEDLE[max(0, min(7, int(round(4.6 - v * 2.6 - (1 - u / 11.0) * 0.8 - (1.8 if u > 9.6 else 0.0)))))])
            # the plate, seen from above and aslant; its edge under it; and on it the boss, with a line of shadow about its foot
            c = None
            if ((u - 11.1) / 2.3) ** 2 + (v / 6.9) ** 2 <= 1.0:
                c = 1.9 - 0.9 * v / 6.9
            if ((u - 12.0) / 2.3) ** 2 + (v / 6.9) ** 2 <= 1.0:
                c = 4.3 - 1.3 * v / 6.9 + (0.7 if ((u - 12.0) / 2.3) ** 2 + (v / 6.9) ** 2 > 0.62 and u > 12.0 else 0.0)
            if ((u - 12.9) / 2.1) ** 2 + (v / 4.6) ** 2 <= 1.0:
                c = 2.2
            if ((u - 13.4) / 2.0) ** 2 + (v / 4.3) ** 2 <= 1.0:
                c = 5.0 - 1.9 * v / 4.3 + (u - 13.4) * 0.25
            if c is not None:
                img.putpixel((x, y), PLASTIC[max(0, min(7, int(round(c))))])
    for x, y, c in ((9, 2, 7), (10, 2, 7), (10, 3, 6), (9, 3, 6)):
        if img.getpixel((x, y))[3]:
            img.putpixel((x, y), PLASTIC[c])
    # the thread: two turns under the plate, and its loose end
    for x, y, c in ((6, 7, 3), (7, 8, 2), (8, 9, 1), (5, 8, 2), (6, 9, 3), (7, 10, 0), (8, 11, 2), (9, 12, 3), (10, 12, 2), (11, 11, 1), (12, 12, 2), (12, 13, 1), (11, 14, 2)):
        img.putpixel((x, y), THREAD[c])
    return img


def pin():
    """All of it on a sheet of 32: the needle (0,0 2x16), the plate from above (4,0 12x12) and from below (16,0 12x12), the boss from above (4,13 8x8), the edges of both (4,22 12x2 and 4,25 8x2)."""
    img = Image.new('RGBA', (32, 32), CLEAR)
    for y in range(16):
        for x in range(2):
            img.putpixel((x, y), NEEDLE[max(0, min(7, int(round((5.6, 3.0)[x] - y * 0.10 + (_hash(x, y // 3, 61) - 0.5) * 0.8))))])
    def disc(x0, y0, n, f, corner):
        for y in range(n):
            for x in range(n):
                e = min(x, y, n - 1 - x, n - 1 - y)
                img.putpixel((x0 + x, y0 + y), PLASTIC[max(0, min(7, int(round(f(x, y, e, n)))))])
    disc(4, 0, 12, lambda x, y, e, n: 3.6 - (x + y - n + 1) * 0.09 + (1.5 if e == 0 and (x < n - 1 and y < n - 1) else -0.9 if e == 0 else 0.0) - (0.9 if e == 1 and (x > 5 and y > 5) else 0.0), 2)
    disc(16, 0, 12, lambda x, y, e, n: (1.0 if e == 0 else 1.8 if e < 4 else 1.3), 2)
    disc(4, 13, 8, lambda x, y, e, n: 4.2 - (x + y - n + 1) * 0.16 + (0.9 if e == 0 and (x < 5 or y < 5) and x < n - 1 and y < n - 1 else -0.8 if e == 0 else 0.0), 1)
    for x, y, c in ((1, 1, 7), (2, 1, 7), (3, 1, 6), (1, 2, 7), (2, 2, 6), (1, 3, 6), (5, 6, 2), (6, 5, 2), (6, 6, 1)):
        img.putpixel((4 + x, 13 + y), PLASTIC[c])
    for x in range(12):
        for y in range(2):
            img.putpixel((4 + x, 22 + y), PLASTIC[max(0, min(7, int(round((5.0, 2.4)[y] - abs(x - 3.2) * 0.17))))])
    for x in range(8):
        for y in range(2):
            img.putpixel((4 + x, 25 + y), PLASTIC[max(0, min(7, int(round((5.8, 3.6)[y] - abs(x - 2.0) * 0.26))))])
    return img


def side(m, x, y, dark):
    """One face of the shaft: drawn out under a hammer, so that no hand's breadth of it is quite like the next; an edge of light on the left, and darker the nearer to the ground."""
    v = 4.4 - (1.0 if dark else 0.0) - y * 0.11 + (1.6, 0.4, -0.3, -1.2)[x] + (_hash(x, y // 2, 11 + dark) - 0.5) * 1.1
    return m[max(0, min(7, int(round(v))))]


def nail(grade, awake=False):
    """All of a nail on one sheet: two faces of the shaft beside one another, the rim of the head, its crown, and its underside."""
    m = METAL[grade]
    img = Image.new('RGBA', (16, 16), CLEAR)
    for y in range(16):
        for x in range(4):
            img.putpixel((x, y), side(m, x, y, 0))
            img.putpixel((x + 4, y), side(m, x, y, 1))
    # the rim: three rows, the light along the upper edge, and dents where it has been struck
    for x in range(8):
        for y in range(3):
            v = (6.2, 4.4, 2.4)[y] - abs(x - 2.5) * 0.28 + (_hash(x, y, 23) - 0.5) * 1.0
            img.putpixel((8 + x, y), m[max(1, min(7, int(round(v))))])
    # the crown
    for y in range(8):
        for x in range(8):
            d = max(abs(x - 3.5), abs(y - 3.5))
            v = 5.0 + (0.9 if d > 3 and (x < 3 or y < 3) else 0.0) - (1.7 if d > 3 and (x > 4 or y > 4) else 0.0) + (_hash(x, y, 31) - 0.5) * 1.1 - (x + y - 7) * 0.10
            if {x, y} <= {0, 7}:
                v -= 1.6
            img.putpixel((8 + x, 3 + y), m[max(1, min(7, int(round(v))))])
    crown = lambda pts, ramp: [img.putpixel((8 + x, 3 + y), ramp[k]) for x, y, k in pts]
    rim = lambda pts, ramp: [img.putpixel((8 + x, y), ramp[k]) for x, y, k in pts]
    if grade == 'bad':
        # it has been pulled before: the marks of teeth, and a crack from edge to middle
        crown(((1, 1, 1), (2, 1, 2), (5, 6, 1), (6, 6, 1), (6, 2, 1), (5, 3, 1), (5, 4, 0), (4, 4, 1)), m)
    if grade == 'midnight':
        # a candle has burnt down on it
        for y in range(8):
            for x in range(8):
                r = math.hypot(x - 3.4, y - 3.2) + (_hash(x, y, 47) - 0.5) * 1.3
                if r < 3.5:
                    img.putpixel((8 + x, 3 + y), WAX[3 if r < 1.4 else 2 if x + y < 7 else 1])
        crown(((3, 3, 0), (4, 3, 1)), GOLD)
        crown(((3, 2, 3), (3, 1, 2)), GOLD)
        rim(((1, 0, 3), (1, 1, 2), (4, 0, 3), (5, 0, 2), (4, 1, 3), (4, 2, 2), (6, 0, 1)), WAX)
    if grade == 'eater':
        for y in range(8):
            for x in range(8):
                d = max(abs(x - 3.5), abs(y - 3.5))
                img.putpixel((8 + x, 3 + y), GOLD[2 if (x < 4) == (y < 4) else 1] if d > 3 else GUM[max(0, min(3, int(round(2.4 - (x + y - 7) * 0.3 + (_hash(x, y, 53) - 0.5) * 1.2))))])
        crown(((1, 0, 3), (0, 1, 3), (0, 2, 3), (2, 0, 3), (2, 2, 3)), GOLD)
        for x in range(8):
            for y in range(3):
                img.putpixel((8 + x, y), GOLD[max(0, min(3, (3, 2, 0)[y] - (1 if x > 5 else 0) + (1 if x == 1 and y else 0)))])
        # the furrows of a tooth
        for y in range(16):
            for x in (1, 6):
                if _hash(x, y, 59) > 0.35:
                    img.putpixel((x, y), m[2 if x == 1 else 1])
    if grade == 'double':
        # it shows whatever is over it: a sky, and along the edge of that a dark line
        for y in range(8):
            for x in range(8):
                t = x + y
                if max(abs(x - 3.5), abs(y - 3.5)) < 3:
                    img.putpixel((8 + x, 3 + y), m[7 if t in (4, 5) else 6 if t in (3, 6) else 5 if t < 3 else 4 if t < 9 else 3 if t < 11 else 2])
        crown(((6, 5, 1), (5, 6, 1), (6, 6, 1)), m)
        for y in range(16):
            # and the shaft too: a bright line down one side of it, and a dark one beside that
            for x, c in ((0, 6), (1, 3), (2, 5), (3, 2), (4, 5), (5, 2), (6, 4), (7, 1)):
                img.putpixel((x, y), m[max(0, c - (1 if y > 9 else 0) - (1 if (y + x) % 7 == 0 else 0))])
    if grade == 'cockerel':
        # rain has run down it, and it has gone green there
        for x, y0, y1 in ((1, 0, 6), (2, 3, 5), (5, 1, 8), (6, 6, 9), (3, 10, 13), (4, 12, 15)):
            for y in range(y0, y1):
                img.putpixel((x, y), RUST[2 if y == y0 else 1 if (x + y) % 3 else 0])
        crown(((0, 6, 1), (1, 7, 1), (1, 6, 0), (7, 1, 1), (6, 0, 2), (6, 1, 0)), RUST)
    if grade == 'thirteenth':
        # a plate of enamel, and the number on it, as on a door
        for y in range(8):
            for x in range(8):
                e = min(x, y, 7 - x, 7 - y)
                if e == 0:
                    img.putpixel((8 + x, 3 + y), m[6 if x < 6 and y < 6 else 3])
                else:
                    img.putpixel((8 + x, 3 + y), ENAMEL[3 if x + y < 9 else 2])
        for x, y in ((1, 2), (2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (4, 1), (5, 1), (6, 2), (5, 3), (6, 4), (4, 5), (5, 5)):
            img.putpixel((8 + x, 3 + y), INK[0])
        img.putpixel((8 + 1, 3 + 6), INK[2]), img.putpixel((8 + 6, 3 + 6), INK[2])
    if grade == 'sleepless':
        lid = METAL['sleepless']
        if awake:
            crown(((1, 3, 0), (1, 4, 0), (2, 2, 0), (2, 5, 0), (3, 1, 0), (4, 1, 0), (3, 6, 0), (4, 6, 0), (5, 2, 0), (5, 5, 0), (6, 3, 0), (6, 4, 0)), lid)
            crown(((2, 3, 1), (2, 4, 1), (3, 2, 2), (4, 2, 3), (3, 3, 3), (3, 4, 2), (3, 5, 1), (4, 5, 2), (5, 3, 2), (5, 4, 1)), EYE)
            crown(((4, 3, 0), (4, 4, 0)), EYE)
            crown(((3, 2, 7),), lid)
        else:
            # shut, with lashes
            crown(((1, 3, 1), (2, 4, 0), (3, 4, 0), (4, 4, 0), (5, 4, 0), (6, 3, 1), (2, 5, 2), (4, 5, 2), (6, 4, 2)), lid)
    # the underside
    for x in range(8):
        for y in range(5):
            img.putpixel((8 + x, 11 + y), m[1 if (x in (0, 7) or y in (0, 4)) else 2])
    return img


def nail_comb():
    """What makes a cock of a nail, its front on the left: the comb from the side (0,0 7x3), from above, before and behind (0,4 1x7, 2,4 and 4,4 1x3); the beak (8,0 on); the rim of the head with an eye that is shut (0,12) and open (8,12)."""
    img = Image.new('RGBA', (16, 16), CLEAR)
    img.paste(rows('.b.b.b.\nbcbcbca\nrcrccra'.replace('r', 'd'), {'a': COMB[0], 'b': COMB[3], 'c': COMB[2], 'd': COMB[1]}, 7, 3), (0, 0))
    for y in range(7):
        if y % 2:
            img.putpixel((0, 4 + y), COMB[3])
    for x in (2, 4):
        for y in range(1, 3):
            img.putpixel((x, 4 + y), COMB[2 if y == 1 else 1])
    for x, y, c in ((8, 0, 3), (9, 0, 3), (8, 1, 1), (9, 1, 1), (8, 2, 3), (9, 2, 3), (8, 3, 2), (9, 3, 2), (8, 4, 0), (9, 4, 0), (8, 5, 0), (9, 5, 0), (11, 0, 3), (12, 0, 2), (11, 1, 1), (12, 1, 1)):
        img.putpixel((x, y), GOLD[c])
    m = METAL['cockerel']
    for k in (0, 8):
        for x in range(8):
            for y in range(3):
                img.putpixel((k + x, 12 + y), m[max(1, min(7, int(round((6.2, 4.4, 2.4)[y] - abs(x - 2.5) * 0.28 + (_hash(x, y, 23) - 0.5) * 1.0))))])
        ink, white = rgb('140c12'), rgb('fff6d9')
        for x, y, c in ((2, 1, ink), (3, 1, ink), (4, 1, ink)) if k == 0 else ((2, 0, white), (3, 0, ink), (2, 1, ink), (3, 1, ink)):
            img.putpixel((k + x, 12 + y), c)
    return img


def nail_thread():
    """The thread, wound under the head: turn upon turn, each with its own light along it."""
    img = Image.new('RGBA', (16, 16), CLEAR)
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), THREAD[(1, 3, 2, 0)[(y * 2 + (x + y) // 3) % 4]])
    return img


def nail_cracks():
    """What the third blow has done to the ground, and the light that comes up through it."""
    img = Image.new('RGBA', (16, 16), CLEAR)
    for k, (a, far) in enumerate(((0.35, 7.6), (1.25, 6.2), (2.05, 7.4), (2.95, 6.0), (3.70, 7.7), (4.55, 6.6), (5.45, 7.2))):
        x, y, turn = 7.5, 7.5, a
        for i in range(int(far * 2)):
            turn += (_hash(k, i, 41) - 0.5) * 0.7
            turn += (a - turn) * 0.3
            x, y = x + math.cos(turn) * 0.5, y + math.sin(turn) * 0.5
            px, py = int(round(x)), int(round(y))
            if 0 <= px < 16 and 0 <= py < 16:
                near = 1.0 - i / (far * 2)
                img.putpixel((px, py), THREAD[3 if near > 0.66 else 2 if near > 0.4 else 1][:3] + (int(70 + 185 * near),))
    return img


def moon_pullers():
    """One of those who found nowhere to stand down here, and took the thread by its other end: from the side, in three moments of a pull. Seen against the moon, and so there is little of it but its shape."""
    k, v, h, y, w = (rgb(c) for c in ('0d0a16', '1c1630', '34294f', 'f2b84a', 'fff0b8'))
    frames = ("""
......hkk...
.....kkkkkv.
.....kkkkkkk
......kkkkv.
.......kk...
kkkkkkkkkk..
..kkkkkkkv..
.......kkk..
.......kkkw.
......kkk.y.
.....kk.kk..
....kk...kk.
""", """
.......hkk..
......kkkkkv
......kkkkkk
.......kkkv.
.......kkk..
.kkkkkkkkk..
...kkkkkkv..
.......kk...
......kkk.w.
.....kkkk.y.
....kk.kk...
..kkk..kkk..
""", """
........hkk.
.......kkkkv
.......kkkkk
........kkkv
.......kkk..
..kkkkkkkk..
....kkkkkv..
......kkk...
.....kkk..w.
....kkkk..y.
..kkk.kk....
.kk...kkk...
""")

    img = Image.new('RGBA', (36, 12), CLEAR)
    for i, f in enumerate(frames):
        img.paste(rows(f, {'k': k, 'v': v, 'h': h, 'y': y, 'w': w}, 12, 12), (12 * i, 0))
    return img


if __name__ == '__main__':
    save(night_vial(), 'item/night_vial.png')
    save(moon_pullers(), 'environment/moon_pullers.png')
    for g in METAL:
        save(nail_item(g), f'item/{g}_nail.png')
        save(nail(g), f'block/nail_{g}.png')
    save(pin_item(), 'item/pin_nail.png')
    save(pin(), 'block/nail_pin.png')
    save(nail('sleepless', True), 'block/nail_sleepless_eye.png')
    save(nail_thread(), 'block/nail_thread.png')
    save(nail_cracks(), 'block/nail_cracks.png')
    save(nail_comb(), 'block/nail_comb.png')
