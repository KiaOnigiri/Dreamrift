"""The hotel: what those who draw its creatures have in common (hotel_forms.py and those after it): the few tones of each stuff, and how the game itself lays them: one tone, and patches of the next."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from bed_form import MODELS, SCALE, POSES, H, Model
from skin import Skin, _hash
from px import rgb

HERE = os.path.dirname(os.path.abspath(__file__))
SIDES = (('left', 1), ('right', -1))
AROUND = {'right': 0, 'front': 100, 'left': 200, 'back': 300}
T = lambda *a: [rgb(c) for c in a]


def own(name):
    return sum(ord(c) * (i + 3) for i, c in enumerate(name))


def pair(s, n):
    """The box of the other side: the same place on the skin, mirrored."""
    return {} if s > 0 else {'like': n, 'mirror': True}


def Q(s):
    return '' if s > 0 else '_'


# ------------------------------------------------------------------ how the game paints: one tone, and patches of the next
def pick(tones, v):
    return tones[max(0, min(len(tones) - 1, int(v)))]


def patches(name, tones, base=2, wide=2, high=2, up=0.20, down=0.22, top=1, foot=0, edge=0):
    """Something plain. up, down: how much of it lies a tone higher or lower, in patches; top: how much lighter its upper face is; edge, foot: what its first and its last row are lifted by."""
    n = own(name)

    def f(t):
        if t.face == 'bottom':
            return pick(tones, base - 2)
        a = t.fx + AROUND.get(t.face, 400)
        h = _hash(a // wide, (t.fy + int(3 * _hash(a // wide, 9, n))) // high, n)
        v = base + (1 if h > 1 - up else -1 if h < down else 0)
        if t.face == 'top':
            return pick(tones, v + top)
        return pick(tones, v + (edge if t.fy == 0 else foot if t.fy == t.fh - 1 else 0))
    return f


def folds(name, tones, base=2, dark=0.24, pale=0.16, long=8, top=1, edge=1, foot=-1, hem=0, skirts=0):
    """Cloth that hangs: upright strokes a tone darker or lighter, that break off and begin again. hem: how many of its last rows are ragged; skirts: how many before the last are a tone darker."""
    n = own(name)

    def f(t):
        if t.face == 'bottom':
            return 'clear' if hem else pick(tones, base - 2)
        a = t.fx + AROUND.get(t.face, 400)
        if t.face == 'top':
            h = _hash(t.fx // 2, t.fy // 2, n + 5)
            return pick(tones, base + top - (1 if h < 0.25 else 0))
        if hem and t.fy >= t.fh - int(hem * (0.4 * _hash(a // 2, 3, n) + 0.8 * _hash(a, 4, n))):
            return 'clear'
        h = _hash(a, 1, n)
        v = base
        if _hash(a, (t.fy + int(long * _hash(a, 2, n))) // long, n + 3) > 0.25:
            v += 1 if h > 1 - pale else -1 if h < dark else 0
        if t.fy >= t.fh - skirts:
            v -= 1
        return pick(tones, v + (edge if t.fy == 0 else foot if t.fy == t.fh - 1 and not hem else 0))
    return f


def card(rows, inks, face='front', x0=0, y0=0):
    """Drawn texel by texel; a dot is left as it is, a dash is a hole."""
    faces = (face,) if isinstance(face, str) else face

    def f(t):
        if t.face not in faces:
            return None
        x, y = t.fx - x0, t.fy - y0
        if 0 <= y < len(rows) and 0 <= x < len(rows[y]):
            c = rows[y][x]
            return None if c == '.' else 'clear' if c == '-' else inks[c]
    return f


def only(faces, f):
    faces = (faces,) if isinstance(faces, str) else faces
    return lambda t: f(t) if t.face in faces else 'clear'


def side(t):
    return t.face not in ('top', 'bottom')


def twin(f, names, *more):
    """A sheet without thickness has two faces in the same place: both must show the same, or they fight."""
    for n in names:
        q = f.faces(n); (x0, y0, w, h), (x1, y1, _, _) = q['front'], q['back']
        for img in (f.img,) + more:
            for y in range(h):
                for x in range(w):
                    img.putpixel((x1 + w - 1 - x, y1 + y), img.getpixel((x0 + x, y0 + y)))


# ------------------------------------------------------------------ what they have in common
GLOVE = T('8a8794', 'b0aeb8', 'd4d3d8', 'eeeeee')
GOLD = T('6b4312', '9c6a1c', 'c9922c', 'e8bd4a', 'fbe58c')
RED = T('4a121c', '6e1c28', '962a35', 'b8434a')
STEEL = T('23232e', '383844', '525160', '716f80', '9795a4')
BLACK = T('08070d', '12111a', '1d1b28', '2b2938')
