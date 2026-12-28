"""The great ones of the deep, made as the game makes its own creatures: few boxes on whole units, four to six flat tones to a stuff, laid by hand or in clusters, and on whoever is as large as a house a texel
three or four times as large as a unit, as the ghast has it. Each is told once: its parts, the boxes they are made of, what each box is made of; from that come both the geometry the game builds
(written into texturedModelData of its class) and its skin, so the two cannot disagree. How a form is told and how hair is laid: bed_form.py.

  m = Great('InsomniaModel', 128, 128)      then m.part(...), m.box(...), @m.body
  m.write()                                 the geometry into the class
  m.save('insomnia')                        the skin, and what of it shines, if anything does
  m.look('out.png', ((-30, 12), ...), 8)    without the game"""
import math, os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import bed_form
from bed_form import Model, shaggy, sleeve, spotted, pelt, _hash, _own
from px import rgb, save

HERE = os.path.dirname(os.path.abspath(__file__))
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'deep', 'client', 'model')
T = lambda *a: [rgb(c) for c in a]
SIDES = (('left', 1), ('right', -1))


def num(v):
    s = '%.4f' % v
    s = s.rstrip('0').rstrip('.') if '.' in s else s
    return ('0' if s in ('-0', '') else s) + ('F' if '.' in s else '.0F')


class Great(Model):
    def __init__(self, cls, w, h, java=JAVA):
        """java: the folder in which its class lies."""
        super().__init__(cls, w, h)
        self.cls, self.notes, self.folder = cls, {}, java

    def note(self, text):
        """What stands over the next part in the class."""
        self.next = text
        return self

    def part(self, name, *a, **k):
        if getattr(self, 'next', None):
            self.notes[name], self.next = self.next, None
        return super().part(name, *a, **k)

    def pair(self, name, parent, pivot, rot=(0, 0, 0), boxes=(), own=False):
        """The same on either side: name_left, and its image name_right. parent: a part, or a pair of which each has its own. A box is (name, at, size); the right one has the skin of the left, turned over."""
        for side, s in SIDES:
            n = '%s_%s' % (name, side); up = parent if parent is None or parent in self.parts else '%s_%s' % (parent, side)
            self.part(n, up, (pivot[0] * s, pivot[1], pivot[2]), (rot[0], rot[1] * s, rot[2] * s))
            for b, at, size in boxes:
                at = at if s > 0 else (-at[0] - size[0], at[1], at[2])
                # (one that has the name of an earlier one has its skin as well)
                k = {'mirror': True} if s < 0 else {}
                if s < 0 or b in self.at:
                    k['like'] = b
                self.box(n, b if s > 0 and b not in self.at else '%s_%s' % (b, n), at, size, **k)
        return name

    # ---- into the class
    def java(self):
        out = ['        ModelData data = new ModelData();', '        ModelPartData root = data.getRoot();']
        var = lambda n: re.sub(r'_(\w)', lambda k: k.group(1).upper(), n)
        parents = {p['parent'] for p in self.parts.values()}
        for n in self.order:
            p = self.parts[n]; b = 'ModelPartBuilder.create()'
            for name, at, size, (u, v), grow, mirror in p['boxes']:
                flat = [k for k, q in zip('XYZ', size) if not q]
                b += '.uv(%d, %d)' % (u, v) + ('.mirrored()' if mirror else '') + '.cuboid(%s' % ', '.join(num(q) for q in (*at, *size)) + (', Flat.%s' % flat[0] if flat else ', new Dilation(%s)' % num(grow) if grow else '') + ')' + ('.mirrored(false)' if mirror else '')
            piv, r = ', '.join(num(q) for q in p['pivot']), ', '.join(num(q) for q in p['rot'])
            t = 'ModelTransform.of(%s, %s)' % (piv, r) if any(p['rot']) else 'ModelTransform.pivot(%s)' % piv if any(p['pivot']) else 'ModelTransform.NONE'
            if n in self.notes:
                out.append('        // ' + self.notes[n])
            out.append('        %s%s.addChild("%s", %s, %s);' % ('ModelPartData %s = ' % var(n) if n in parents else '', var(p['parent']) if p['parent'] else 'root', n, b, t))
        out.append('        return TexturedModelData.of(data, %d, %d);' % (self.w, self.h))
        return '\n'.join(out)

    def write(self, cls=None, into='texturedModelData'):
        p = os.path.join(self.folder, (cls or self.cls) + '.java'); s = open(p, encoding='utf-8').read()
        a = s.index('{\n', s.index('TexturedModelData %s()' % into)) + 2; b = s.index('\n    }\n', a)
        now = s[:a] + self.java() + s[b:]
        if now != s:
            open(p, 'w', encoding='utf-8').write(now)

    # ---- the skin
    def dress(self, variant=0):
        f = self.skin(variant)
        # of a sheet one face is drawn, and of what is not there none
        for name, u, v, w, h, d, *_ in self.boxes:
            if not (w and h and d):
                keep = 'right' if not w else 'top' if not h else 'front'
                for face, (x, y, fw, fh) in f.faces(name).items():
                    if face != keep:
                        for j in range(fh):
                            for i in range(fw):
                                f.px[x + i, y + j] = (0, 0, 0, 0)
        return f

    def save(self, name, variant=0, folder='entity/deep/'):
        f = self.dress(variant); save(f.img, folder + name + '.png')
        if f.glow.img.getbbox():
            save(f.glow.img, folder + name + '_glow.png')
        return f

    # ---- without the game
    def tree(self, pose=None):
        t = super().tree(pose)

        def thin(n):
            n['quads'] = [q for q in n['quads'] if len({tuple(round(c, 4) for c in p[:3]) for p in q}) == 4]
            seen = []
            for q in n['quads']:
                k = sorted(tuple(round(c, 3) for c in p[:3]) for p in q)
                if k not in [s[0] for s in seen]:
                    seen.append((k, q))
            n['quads'] = [q for _, q in seen]
            for c in n['children']:
                thin(c)
        thin(t)
        return t

    def look(self, out, views=((-32, 14), (32, 14), (145, 16)), px=8, poses=({},), variant=0, bg=(64, 78, 96, 255)):
        sys.path.insert(0, os.path.join(HERE, 'preview'))
        from render import quads, draw
        f = self.dress(variant); tex = [(f.img, False), (f.glow.img, True)]
        ims = [draw(quads(self.tree(p)), tex, yaw=y, pitch=t, px=px, bg=bg) for p in poses for y, t in views]
        w, h = sum(i.width for i in ims) + 6 * len(ims), max(i.height for i in ims)
        o = Image.new('RGBA', (w, h), bg); x = 0
        for i in ims:
            o.paste(i, (x, h - i.height)); x += i.width + 6
        if out:
            o.convert('RGB').save(out); print(out, o.size, self.w, 'x', self.h, sum(len(p['boxes']) for p in self.parts.values()), 'boxes')
        return o


# ---- how things are drawn
def card(rows, inks, face='front', x0=0, y0=0):
    """Drawn pixel by pixel: a dot is left as it is, a dash is a hole."""
    rows = rows.split() if isinstance(rows, str) else rows

    def f(t):
        if t.face != face:
            return None
        x, y = t.fx - x0, t.fy - y0
        if 0 <= y < len(rows) and 0 <= x < len(rows[y]):
            c = rows[y][x]
            return None if c == '.' else 'clear' if c == '-' else inks[c]
    return f


def shine(g, inks, much=0.62):
    """The same, and what has one of these inks shines: so much of its light is its own. (It is laid over what the light of the place makes of it: the whole of it would be white.)"""
    def on(f):
        def h(t):
            c = f(t)
            if c is not None and not isinstance(c, (str, float)) and tuple(c) in {tuple(i) for i in inks}:
                g.px[t.u, t.v] = tuple(int(q * much) for q in c[:3]) + (255,)
            return c
        return h
    return on


def line(x0, y0, x1, y1):
    """The texels of a line from one to the other, one after another."""
    x0, y0, x1, y1 = (int(round(q)) for q in (x0, y0, x1, y1)); n = max(abs(x1 - x0), abs(y1 - y0), 1)
    return [(int(math.floor(x0 + (x1 - x0) * i / n + 0.5)), int(math.floor(y0 + (y1 - y0) * i / n + 0.5))) for i in range(n + 1)]


def _within(x, y, poly):
    """Whether a spot lies in a polygon."""
    n, c = len(poly), False
    for i in range(n):
        (a, b), (p, q) = poly[i], poly[i - 1]
        if (b > y) != (q > y) and x < (p - a) * (y - b) / (q - b) + a:
            c = not c
    return c


def webbed(root, tips, dip=0.22, bone=None):
    """A fin: rays that go out from one spot (or each from its own), clean lines of one texel, and between them a skin whose edge is drawn in. Gives {(across, along): what}: 'ray', 'bone' for the one that is
    of bone, 'edge', 'skin'. root: a spot, or a list of as many as there are tips. dip: how deep the skin is drawn in between two."""
    roots = root if isinstance(root[0], (tuple, list)) else [root] * len(tips)
    got = {}
    for i in range(len(tips) - 1):
        r0, r1, a, b = roots[i], roots[i + 1], tips[i], tips[i + 1]
        mid = tuple(((a[k] + b[k]) / 2) * (1 - dip) + ((r0[k] + r1[k]) / 2) * dip for k in (0, 1))
        poly = [r0, a, mid, b, r1] if r0 != r1 else [r0, a, mid, b]
        xs, ys = [q[0] for q in poly], [q[1] for q in poly]
        for y in range(int(min(ys)) - 1, int(max(ys)) + 2):
            for x in range(int(min(xs)) - 1, int(max(xs)) + 2):
                if _within(x + 0.5, y + 0.5, [(p + 0.5, q + 0.5) for p, q in poly]):
                    got[x, y] = 'skin'
    all_ = {q for i, (r, t) in enumerate(zip(roots, tips)) for q in line(*r, *t)} | set(got)
    cx, cy = (sum(r[k] for r in roots) / len(roots) for k in (0, 1))
    for (x, y) in list(got):
        d = math.hypot(x - cx, y - cy) or 1.0
        n = (x + int(round((x - cx) / d)), y + int(round((y - cy) / d)))
        if n not in all_:
            got[x, y] = 'edge'
    for i, (r, t) in enumerate(zip(roots, tips)):
        for q in line(*r, *t):
            got[q] = 'bone' if i == bone else 'ray'
    return got


def laid(got, inks, across, along):
    """What webbed() gave, laid on a sheet: across and along say which texel of it one stands on (t -> number)."""
    def f(t):
        q = got.get((int(math.floor(across(t))), int(math.floor(along(t)))))
        return 'clear' if q is None else inks[q]
    return f


def mottled(name, tones, base=1, much=0.2, cell=2, up=1, down=-1):
    """One tone, and blots of the ones next to it, so many texels wide; lighter above and darker below."""
    n = _own(name)

    def f(t):
        h = _hash((t.fx + (t.fy // cell) % 2) // cell, t.fy // cell, n + 100 * 'top bottom right front left back'.split().index(t.face))
        v = base + (1 if h > 1 - much else -1 if h < much else 0) + (up if t.face == 'top' else down if t.face == 'bottom' else 0)
        return tones[max(0, min(len(tones) - 1, v))]
    return f
