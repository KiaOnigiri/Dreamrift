"""What the hotel is made of: its colours, and how its woods, cloths, brass and paper are laid on a picture of 16 by 16. Used by hotel_tex.py and the
others that draw for the hotel. Light falls from the upper left; steps of tone are even (tone.py); nothing is noise."""
import json, math
from PIL import Image
from px import rgb, save, sprite
from tone import tones, blend, step, at, lab, unlab, draw, Part, ball, rod, sheet, facets, fade, puff, glow, level, both, grain, M
from stuff import nz, even, ranked, tidy, paint, shadow, _hash

CLEAR = (0, 0, 0, 0)
DYES = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black']
# sixteen dyes as an old hotel would have them: deep, a little dusty, the shadows cool or red, the lights warm. Eleven tones each
DYE = {
    'white': tones('8a7a66', 'a89a84', 'c8bca6', 'e2d8c4', 'f2ebdc', 'fcf9f2', n=11),
    'orange': tones('43180a', '6e300e', '9a5016', 'c07626', 'dc9c44', 'f0c47c', n=11),
    'magenta': tones('2a0826', '4a1442', '6e2662', '924284', 'b468a4', 'd49ac6', n=11),
    'light_blue': tones('22384e', '3a5a78', '567c9e', '7c9fc0', 'a6c2dc', 'd2e4f2', n=11),
    'yellow': tones('4a300c', '745214', '9e7824', 'c49c40', 'deC070'.lower(), 'f4e2ac', n=11),
    'lime': tones('22360e', '3c561c', '5a7a2e', '7e9e48', 'a6c072', 'd2e0a8', n=11),
    'pink': tones('4e1c2a', '763646', '9e5668', 'c27c8a', 'dca6ac', 'f2d2d2', n=11),
    'gray': tones('16181e', '282b32', '3e424a', '585d67', '787e89', 'a0a6af', n=11),
    'light_gray': tones('48484c', '66666a', '868688', 'a6a6a6', 'c6c6c2', 'e6e6e0', n=11),
    'cyan': tones('08262c', '104248', '1e6066', '368286', '62a4a2', '9ecac2', n=11),
    'purple': tones('180a2c', '2c164c', '452a70', '624692', '886cb4', 'b69cd6', n=11),
    'blue': tones('0a1230', '14204a', '213466', '345084', '5674a6', '8ca4cc', n=11),
    'brown': tones('1c0e06', '34200f', '50341c', '70502e', '947248', 'bc9c72', n=11),
    'green': tones('081c12', '123420', '205032', '366e4a', '5a9068', '92b896', n=11),
    'red': tones('26040c', '460a14', '6a141e', '902630', 'b44444', 'd87c6c', n=11),
    'black': tones('08070c', '13111a', '201e2a', '312f3d', '474556', '646274', n=11),
}
WOOD = {
    'mahogany': tones('1e0806', '35110c', '501c14', '6c2c1e', '88402a', 'a45a3a', 'c47e56', n=11),
    'walnut': tones('200f08', '381e10', '502e1a', '6c4226', '885a36', 'a6784e', 'c49a6e', n=11),
    'cream': tones('8e7a5c', 'b09c7c', 'cebd9c', 'e2d5b8', 'f0e7d0', 'faf5e6', 'fffef8', n=11),
    'navy': tones('0a0f20', '141c36', '1f2b4c', '2d3d64', '40547e', '5a719a', '8098bc', n=11),
}
FELLOW = tones('0c081e', '1a1238', '2e2058', '4a347c', '6e54a0', '9c84c6', 'd4c8ee', n=11)                     # the wood of the doors that lead to each other
BRASS = tones('3a1e08', '603a0e', '8a5c18', 'b48228', 'd6a83e', 'ecca66', 'fbe79c', 'fffadc', n=11)
IRON = tones('0e0e14', '1c1d26', '2e3039', '44474f', '5e626b', '7e838c', 'a4a9b0', n=11)
STEEL = tones('2e323c', '4a505c', '6a717e', '8e95a1', 'b0b6c0', 'd2d6dc', 'f4f6f8', n=11)
LINEN = tones('8c8494', 'aca6b2', 'cac5cc', 'e0dcdf', 'f0edec', 'faf8f5', 'ffffff', n=11)
MARBLE = tones('8a8490', 'a8a2aa', 'c2bdc2', 'd8d4d6', 'e8e5e4', 'f4f2ef', 'fffefa', n=11)
PLASTER = tones('a0947e', 'b8ac94', 'ccc1aa', 'dcd3be', 'e9e2d0', 'f4efe2', 'fdfbf4', n=11)
LEATHER = tones('1e0e06', '361b0c', '522c14', '704220', '8e5c30', 'ae7c48', 'cea26c', n=11)
PAPER = tones('8a6a42', 'b09064', 'ceb488', 'e2cea6', 'f0e2c4', 'f9f1de', 'fffcf2', n=11)
LEAF = tones('0a2010', '16381c', '27542a', '3e723a', '5e9250', '88b272', 'bcd49c', n=11)
WARM = tones('6a2c0a', '9e5214', 'd08426', 'f0b248', 'fcd880', 'fef2c0', 'fffdf0', n=11)      # what a lamp throws
EMBER = tones('3a0a04', '7a1c06', 'bc420c', 'ec7a1a', 'fcb03c', 'fede7c', 'fffbd8', n=11)
VELVET = DYE['red']

# What of the hotel's furniture there is that hangs from a ceiling head down, and what of it floats in high water
TURNED = ['armchair', 'banquette', 'bed', 'nightstand', 'dresser', 'wardrobe', 'table', 'tea_set', 'suitcase_small', 'suitcase_medium', 'suitcase_large', 'radiator', 'mirror', 'picture', 'plant', 'coat_rack', 'umbrella_stand',
          'basin', 'bath', 'piano', 'table_lamp', 'sconce', 'chandelier', 'radio', 'hearth', 'mantel', 'curtain', 'portiere', 'phone', 'vending'] + [f'{k}_{x}' for k in ('skirting', 'cornice', 'counter', 'door') for x in WOOD]
FLOATING = ['armchair', 'bed', 'nightstand', 'table', 'suitcase_small', 'suitcase_medium', 'suitcase_large']

def new(w=16, h=16, c=CLEAR):
    return Image.new('RGBA', (w, h), c)

# One step of light. What is built of boxes, and most of what is laid or hung, has no more tones than such steps: four or five to a stuff, in patches, as the game's own stuffs have (_few: whether that holds now)
STEP = 1.25
_few = [0]

def whole(t):
    return math.floor(t / STEP + 0.5) * STEP

def tone(r, t):
    """The t-th tone of a ramp of eleven; between two of them where t falls between."""
    t = max(0.0, min(len(r) - 1, whole(t) if _few[0] else t))
    return r[int(t)] if t == int(t) else blend(r[int(t)], r[min(len(r) - 1, int(t) + 1)], t - int(t))

def put(img, x, y, c):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), c)

def field(img, x0, y0, w, h, r, f):
    """Paints a rectangle of a picture: f(i, j) is the tone at i, j of it, kept to half tones."""
    for j in range(h):
        for i in range(w):
            t = f(i, j)
            if t is not None:
                put(img, x0 + i, y0 + j, tone(r, round(t * 2) / 2))
    return img

def rows(img, x0, y0, art, pal):
    """Lays a small picture of letters: pal gives a letter its colour, or a ramp and a tone."""
    for j, row in enumerate(art.strip('\n').split('\n')):
        for i, ch in enumerate(row):
            if ch in '. ':
                continue
            c = pal[ch]
            put(img, x0 + i, y0 + j, tone(*c) if len(c) == 2 else c)
    return img

def grain_at(x, y, seed, along='x', ln=5, amount=1.0):
    """The run of wood: strokes of one step, each line its own. How much is of no matter, only whether there is any."""
    a, b = (x, y) if along == 'x' else (y, x)
    off = int(_hash(b, 3, seed) * 11)
    n = ln + int(_hash(b, 4, seed) * 4)
    k = _hash(((a + off) % 16) // n, b, seed + 1)
    return 0.0 if not amount else -STEP if k < 0.24 else STEP if k > 0.88 else 0.0

def wood_piece(img, x0, y0, w, h, r, base=5.0, along='x', seed=1, lit=(1.4, 0.8, -1.2, -0.8), amount=0.6):
    """A worked piece of wood: grain along it, its upper and left edge in the light, its lower and right in shadow. lit: up, left, down, right."""
    def by(v):
        return 0.0 if abs(v) < 0.45 else math.copysign(STEP * (2 if abs(v) > 2.0 else 1), v)
    def f(i, j):
        edge = by(lit[0]) if j == 0 else by(lit[2]) if j == h - 1 and h > 1 else by(lit[1]) if i == 0 else by(lit[3]) if i == w - 1 and w > 1 else 0.0
        return whole(base) + (edge or grain_at(i + x0, j + y0, seed, along, amount=amount))
    return field(img, x0, y0, w, h, r, f)

def bead(img, x0, y0, n, r, across=True, tones_=(8, 5, 3)):
    """A thin round moulding, as many pixels thick as there are tones."""
    for k, t in enumerate(tones_):
        for i in range(n):
            put(img, x0 + (i if across else k), y0 + (k if across else i), tone(r, t))
    return img

def shade(img, x, y, w, h, by):
    return shadow(img, x, y, w, h, by, (22, 10, 24, 255))

def block(img, name):
    save(img, f'block/hotel_{name}.png')
def thing(img, name):
    save(img, f'item/hotel_{name}.png')


# ================================================================================================ things built of boxes
# A piece of furniture is a list of boxes. Every face of every box gets a place of its own on the picture of the piece, at one pixel to a sixteenth of a
# block, and is painted for the size it has: so no face is stretched, and each has its lit edge and its shaded one. Faces that are alike share their place.
class Piece:
    def __init__(s, name, size=64, seed=1, cutout=False):
        s.name, s.size, s.seed, s.cutout = name, size, seed, cutout
        s.img = new(size, size)
        s.els, s.shelves, s.known, s.out = [], [], {}, []
        s.shift = (0, 0, 0)
        s.backs = True                                                    # whether its side to the south, where it was left out, is the back of a thing that hangs on a wall

    def place(s, w, h):
        """Finds room for w by h pixels: on the lowest shelf it fits, or on a new one."""
        best = None
        for sh in s.shelves:                                              # [y, height, next x]
            if sh[1] >= h and sh[2] + w <= s.size and (best is None or sh[1] < best[1]):
                best = sh
        if best is None or best[1] > h + 3:
            y = s.shelves[-1][0] + s.shelves[-1][1] if s.shelves else 0
            if y + h <= s.size:
                best = [y, h, 0]
                s.shelves.append(best)
            elif best is None:
                raise SystemExit(f'{s.name}: no room for {w}x{h} on {s.size}')
        x = best[2]
        best[2] += w
        return x, best[0]

    def face(s, w, h, side, mat, over, seed):
        W, H = int(math.ceil(w - 1e-6)), int(math.ceil(h - 1e-6))
        key = (W, H, mat.key, side if side in ('up', 'down') else 'side', seed) if over is None and mat.key else None
        if key and key in s.known:
            x, y = s.known[key]
        else:
            x, y = s.place(W, H)
            _few[0] += 1
            mat(s.img, x, y, W, H, side, seed)
            if over:
                over(s.img, x, y, W, H)
            _few[0] -= 1
            if key:
                s.known[key] = (x, y)
        k = 16.0 / s.size
        r = lambda v: round(v * k, 4)
        return [r(x), r(y), r(x + w), r(y + h)]

    def box(s, a, b, mat, skip=(), over=None, turn=None, only=None, shade=True, seed=None, mats=None):
        """a, b: corners. skip: faces nobody sees (sealed() puts back what is seen of them after all). over: side -> a painter that goes over the face.
        turn: (origin, axis, angle). only: nothing but these faces, for what is as thin as a picture."""
        over, mats = over or {}, mats or {}
        a = [a[i] + s.shift[i] for i in range(3)]; b = [b[i] + s.shift[i] for i in range(3)]
        dx, dy, dz = b[0] - a[0], b[1] - a[1], b[2] - a[2]
        sizes = {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}
        faces, left = {}, []
        for side in (only or ('north', 'south', 'east', 'west', 'up', 'down')):
            w, h = sizes[side]
            if w <= 0 or h <= 0:
                continue
            what = (w, h, side, mats.get(side, mat), over.get(side), s.seed if seed is None else seed)
            if side in skip:
                left.append(what)
                continue
            f = {'texture': '#t', 'uv': s.face(*what)}
            if side == 'down' and a[1] == 0:
                f['cullface'] = 'down'
            faces[side] = f
        el = {'from': [round(v, 4) for v in a], 'to': [round(v, 4) for v in b], 'faces': faces}
        s.out += [(len(s.els), q) for q in left]
        if turn:
            o = [turn[0][i] + s.shift[i] for i in range(3)]
            el['rotation'] = {'origin': o, 'axis': turn[1], 'angle': turn[2]}
        if not shade:
            el['shade'] = False
        s.els.append(el)
        return s

    def sheet(s, a, b, over, sides, turn=None, shade=True):
        """A flat picture: cloth, leaves, a flame. over(img, x, y, w, h) paints it; both sides show the same."""
        none = Mat(lambda *q: None, None)
        a = [a[i] + s.shift[i] for i in range(3)]; b = [b[i] + s.shift[i] for i in range(3)]
        dx, dy, dz = b[0] - a[0], b[1] - a[1], b[2] - a[2]
        w, h = {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}[sides[0]]
        uv = s.face(w, h, sides[0], none, over, 0)
        faces = {}
        for i, side in enumerate(sides):
            faces[side] = {'texture': '#t', 'uv': uv if i == 0 else [uv[2], uv[1], uv[0], uv[3]]}
        el = {'from': [round(v, 4) for v in a], 'to': [round(v, 4) for v in b], 'faces': faces}
        if turn:
            el['rotation'] = {'origin': [turn[0][i] + s.shift[i] for i in range(3)], 'axis': turn[1], 'angle': turn[2]}
            if len(turn) > 3:
                el['rotation']['rescale'] = turn[3]
        if not shade:
            el['shade'] = False
        s.els.append(el)
        return s

    def at(s, x, y, z):
        s.shift = (x, y, z)
        return s

    def sealed(s):
        """Goes over the finished piece: a face that was left out but can be looked at is drawn, and of two faces in one plane one is put a hair before the other."""
        shape = [(el['from'], el['to'], sorted(el['faces']), el.get('rotation')) for el in s.els]
        out = [(k, q[2]) for k, q in s.out]
        key = json.dumps([shape, out])
        if key not in _SEALED:
            open_ = _open_faces(s.els, [(s.els[k], side) for k, side in out], s.backs)
            for i in open_:
                s.els[out[i][0]]['faces'][out[i][1]] = None               # (they are there when it is looked for what lies in one plane)
            _SEALED[key] = (open_, _one_over_another(s.els))
        open_, moved = _SEALED[key]
        for i in open_:
            k, q = s.out[i]
            s.els[k]['faces'][q[2]] = {'texture': '#t', 'uv': s.face(*q)}
            if q[2] == 'south' and s.els[k]['to'][2] == 16:
                s.els[k]['faces'][q[2]]['cullface'] = 'south'
        for i, end, axis, v in moved:
            s.els[i][end][axis] = v
        return s


# ---- what is seen of a piece
_SEALED = {}
_ENDS = {'west': (0, 'from'), 'east': (0, 'to'), 'down': (1, 'from'), 'up': (1, 'to'), 'north': (2, 'from'), 'south': (2, 'to')}
_WAYS = [(x, y, z) for x in range(-2, 3) for y in range(-2, 3) for z in range(-2, 3) if max(abs(x), abs(y), abs(z)) == 2]

def _turned(el, q, back=False):
    """A point of a turned box as it stands in the block; back: the other way."""
    r = el.get('rotation')
    if not r:
        return q
    a, (i, j) = math.radians(-r['angle'] if back else r['angle']), {'x': (1, 2), 'y': (2, 0), 'z': (0, 1)}[r['axis']]
    q, o = list(q), r['origin']
    u, v = q[i] - o[i], q[j] - o[j]
    q[i], q[j] = o[i] + u * math.cos(a) - v * math.sin(a), o[j] + u * math.sin(a) + v * math.cos(a)
    return q

def _solid(el):
    return all(el['to'][k] - el['from'][k] > 0.05 for k in range(3))

def _in_way(el, q, d):
    """Whether a line from q along d goes through a box."""
    a, b = _turned(el, q, True), _turned(el, [q[k] + d[k] for k in range(3)], True)
    lo, hi = 0.0, 1e9
    for k in range(3):
        v = b[k] - a[k]
        if abs(v) < 1e-9:
            if not el['from'][k] <= a[k] <= el['to'][k]:
                return False
            continue
        t = sorted(((el['from'][k] - a[k]) / v, (el['to'][k] - a[k]) / v))
        lo, hi = max(lo, t[0]), min(hi, t[1])
    return lo <= hi

def _open_faces(els, out, backs=True):
    """Which of the faces left out somebody can look at. Nobody looks through the wall a thing hangs on or through its other half in the next block; but its back is seen
    when it lies on the ground or is held, and so is what it has underneath."""
    solid = [el for el in els if _solid(el)]
    flush = lambda el, side: not el.get('rotation') and el[_ENDS[side][1]][_ENDS[side][0]] == (16 if _ENDS[side][1] == 'to' else 0)
    shut = {_ENDS[side] for el, side in out if flush(el, side)}
    found = []
    for n, (el, side) in enumerate(out):
        if flush(el, side):
            if side == 'south' and backs:
                found.append(n)
            continue
        axis, end = _ENDS[side]
        s = 1 if end == 'to' else -1
        u, v = [k for k in range(3) if k != axis]
        step = [max(2, round((el['to'][k] - el['from'][k]) * 2)) for k in (u, v)]
        def seen(i, j):
            q = [0, 0, 0]
            q[axis] = el[end][axis] + 0.02 * s
            q[u], q[v] = (el['from'][k] + (c + 0.5) * (el['to'][k] - el['from'][k]) / m for k, c, m in zip((u, v), (i, j), step))
            for o in els:                                                 # a picture laid right over it
                if o is not el and side in o['faces'] and o.get('rotation') == el.get('rotation') and abs(o[end][axis] - el[end][axis]) < 0.03 and all(o['from'][k] <= q[k] <= o['to'][k] for k in (u, v)):
                    return False
            to = list(q)
            to[axis] += s
            q, to = _turned(el, q), _turned(el, to)
            near = [o for o in solid if o is not el]
            if any(all(o['from'][k] <= c <= o['to'][k] for k, c in enumerate(_turned(o, q, True))) for o in near):
                return False
            for d in _WAYS:
                if sum((to[k] - q[k]) * d[k] for k in range(3)) <= 0.3:
                    continue
                gone = False
                for k, e in shut:
                    if (d[k] > 0) == (e == 'to') and d[k]:
                        t = ((16 if e == 'to' else 0) - q[k]) / d[k]
                        gone = gone or t >= 0 and all(-16 < q[c] + d[c] * t < 32 for c in range(3) if c != k)
                if not gone and not any(_in_way(o, q, d) for o in near):
                    return True
            return False
        if any(seen(i, j) for i in range(step[0]) for j in range(step[1])):
            found.append(n)
    return found

def _one_over_another(els):
    """Faces that lie in one plane and over one another would flicker: the later one is put forward by the breadth of a hair."""
    moved, at = [], [{side: el[_ENDS[side][1]][_ENDS[side][0]] for side in el['faces']} for el in els]
    for j, b in enumerate(els):
        for side in at[j]:
            axis, end = _ENDS[side]
            if side == 'down' and at[j][side] == 0:
                continue
            s, was = 1 if end == 'to' else -1, at[j][side]
            over = [i for i in range(j) if side in at[i] and els[i].get('rotation') == b.get('rotation')
                    and math.prod(max(0.0, min(els[i]['to'][k], b['to'][k]) - max(els[i]['from'][k], b['from'][k])) for k in range(3) if k != axis) > 0.02]
            while any(abs(at[i][side] - at[j][side]) < 0.02 for i in over):
                at[j][side] = round(at[j][side] + 0.03 * s, 4)
            if at[j][side] != was:
                moved.append((j, end, axis, at[j][side]))
    return moved


class Mat:
    """What a face is made of: a painter (img, x, y, w, h, side, seed), and a name by which two faces are known to be alike."""
    def __init__(s, f, key):
        s.f, s.key = f, key

    def __call__(s, *a):
        s.f(*a)


def m_wood(r, base=5.0, amount=0.6, along=None, name=None, cut=''):
    """cut: where the piece goes on into its neighbour and has no edge: any of t, b, l, r."""
    def f(img, x, y, w, h, side, seed):
        way = along or ('x' if w >= h else 'y')
        if side == 'up':
            lit = (0.9, 0.6, -0.3, -0.3) if min(w, h) > 2 else (0.5, 0.0, 0.0, 0.0)
            wood_piece(img, x, y, w, h, r, base + 1.0, way, seed + 3, lit, amount)
        elif side == 'down':
            wood_piece(img, x, y, w, h, r, base - 2.0, way, seed + 5, (0, 0, 0, 0), amount)
        else:
            lit = (1.5, 0.8, -1.2, -0.9) if w > 2 and h > 2 else (1.4, 0.5, -0.9, -0.5) if h > 1 else (0.8, 0.0, 0.0, 0.0)
            if w == 1:
                lit = (lit[0], 0.0, lit[2], 0.0)
            lit = tuple(0.0 if c in cut else v for c, v in zip('tlbr', lit))
            wood_piece(img, x, y, w, h, r, base, way, seed, lit, amount)
    return Mat(f, ('wood', name or id(r), base, along, cut))


def _edge(i, j, w, h):
    """What the light does to the edge of a face: a step up on its upper and left one, a step down on the others."""
    return (STEP if j == 0 and h > 1 else -STEP if j == h - 1 and h > 1 else STEP if i == 0 and w > 2 else -STEP if i == w - 1 and w > 2 else 0.0)


def _patch(x, y, seed, dark, pale, wide=2, high=2):
    """One step darker or lighter here and there, in patches."""
    k = _hash((x + (y // high) % 2) // wide, y // high, seed)
    return -STEP if k < dark else STEP if k > 1.0 - pale else 0.0


def m_brass(base=6.0, r=None, name='brass'):
    """Turned or cast: one tone, a lit edge and a dark one, and a pixel of light near its corner."""
    r = r or BRASS
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                t = whole(base) + (STEP if side == 'up' else -2 * STEP if side == 'down' else 0.0)
                if side != 'down':
                    e = _edge(i, j, w, h)
                    t += min(0.0, e) if side == 'up' else e or (STEP if (i, j) == (1, 1) and w > 3 and h > 3 else _patch(x + i, y + j, seed + 47, 0.10, 0.06))
                put(img, x + i, y + j, tone(r, t))
    return Mat(f, (name, base))


def m_cloth(r, base=5.0, swell=1.0, name=None):
    """Upholstery: one tone and patches of the next, lighter above and darker below."""
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                t = whole(base) + (STEP if side == 'up' else -2 * STEP if side == 'down' else 0.0)
                e = _edge(i, j, 1, h) if h > 2 and side not in ('up', 'down') else -STEP if side == 'up' and min(w, h) > 4 and (i in (0, w - 1) or j in (0, h - 1)) else 0.0
                put(img, x + i, y + j, tone(r, t + (e or _patch(x + i, y + j, seed + 40, 0.16, 0.14))))
    return Mat(f, ('cloth', name or id(r), base, swell))


def m_smooth(r, base=6.0, slope=1.0, edge=1.0, name=None):
    """Anything smooth: enamel, marble, porcelain, painted iron. One tone, its upper edge in the light and its lower one in shadow."""
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                t = whole(base) + (STEP if side == 'up' else -2 * STEP if side == 'down' else 0.0)
                e = _edge(i, j, w, h) if edge and side not in ('up', 'down') and h > 2 else 0.0
                put(img, x + i, y + j, tone(r, t + (e or _patch(x + i, y + j, seed + 53, 0.07, 0.05, 3, 2))))
    return Mat(f, ('smooth', name or id(r), base, slope, edge))


def m_flat(r, t, name=None):
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, tone(r, t))
    return Mat(f, ('flat', name or id(r), t))


def art(pal, *lines):
    """An overlay of letters for a face, laid from its upper left corner."""
    text = '\n'.join(lines)
    return lambda img, x, y, w, h: rows(img, x, y, text, pal)
