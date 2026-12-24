"""«Under the bed»: whoever moves there. Each is told once, here: its parts, the boxes they are made of and what each box is made of. From that come both
the geometry the game builds (client/BedForms.java, written by this) and the skin it is drawn with, so the two cannot disagree.
    python3 tools/bed_mobs.py            all of it
    python3 tools/bed_mobs.py look out.png name ...   how they look, without the game"""
import sys, os, math, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb
from skin import Skin, cols, plain, cloth, fur, stone, soft, thread, plates, smoke, _hash, _smooth
from bed_tex import DYES, WOODS, METALS

HERE = os.path.dirname(os.path.abspath(__file__))
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'bed', 'client', 'BedForms.java')
MODELS = {}


def D(name):
    return cols(*DYES[name])


def Wd(name):
    return cols(*WOODS[name])


def Mt(name):
    return cols(*METALS[name])


class Model:
    def __init__(self, name, w, h, skins=1):
        self.name, self.w, self.h = name, w, h
        self.parts, self.order, self.boxes = {}, [], []
        self.used = [[False] * w for _ in range(h)]
        self.at = {}
        self.paints = []
        MODELS[name] = self

    def part(self, name, parent=None, pivot=(0, 0, 0), rot=(0, 0, 0)):
        self.parts[name] = {'parent': parent, 'pivot': pivot, 'rot': tuple(math.radians(a) for a in rot), 'boxes': []}
        self.order.append(name)
        return name

    def _room(self, w, h):
        for v in range(0, self.h - h + 1):
            u = 0
            while u + w <= self.w:
                hit = None
                for y in range(v, v + h):
                    row = self.used[y]
                    for x in range(u + w - 1, u - 1, -1):
                        if row[x]:
                            hit = x
                            break
                    if hit is not None:
                        break
                if hit is None:
                    for y in range(v, v + h):
                        for x in range(u, u + w):
                            self.used[y][x] = True
                    return u, v
                u = hit + 1
        raise SystemExit(f'{self.name}: no room on the skin for a box {w} by {h}')

    def box(self, part, name, at, size, ramp=None, grain=plain, grow=0.0, like=None, mirror=False, **kw):
        w, h, d = size
        if like:
            u, v = self.at[like]
        else:
            u, v = self._room(2 * (w + d), h + d)
            self.at[name] = (u, v)
            self.boxes.append((name, u, v, w, h, d, ramp, grain, kw))
        self.parts[part]['boxes'].append((name, at, size, (u, v), grow, mirror))
        return name

    def paint(self, f):
        """What is drawn by hand over the lit boxes: f(skin, variant)."""
        self.paints.append(f)
        return f

    def skin(self, variant=0, ramps=None):
        s = Skin(self.w, self.h)
        for i, (name, u, v, w, h, d, ramp, grain, kw) in enumerate(self.boxes):
            r = ramp(variant) if callable(ramp) else ramp
            s.box(name, u, v, w, h, d, r, grain, seed=kw.get('seed', 3 + i * 7), **{k: q for k, q in kw.items() if k != 'seed'})
        for f in self.paints:
            f(s, variant)
        return s

    # ---- as the game builds it
    def java(self):
        out = [f'    static TexturedModelData {self.name}() {{', '        ModelData data = new ModelData();', '        ModelPartData root = data.getRoot();']
        for n in self.order:
            p = self.parts[n]
            b = 'ModelPartBuilder.create()'
            for (name, at, size, (u, v), grow, mirror) in p['boxes']:
                b += f'.uv({u}, {v})' + ('.mirrored()' if mirror else '') + f'.cuboid({at[0]:.4g}F, {at[1]:.4g}F, {at[2]:.4g}F, {size[0]}.0F, {size[1]}.0F, {size[2]}.0F' + (f', new Dilation({grow}F)' if grow else '') + ')' + ('.mirrored(false)' if mirror else '')
            r = p['rot']
            t = f"ModelTransform.of({p['pivot'][0]:.4g}F, {p['pivot'][1]:.4g}F, {p['pivot'][2]:.4g}F, {r[0]:.6g}F, {r[1]:.6g}F, {r[2]:.6g}F)"
            parent = 'root' if p['parent'] is None else 'p_' + p['parent']
            out.append(f'        ModelPartData p_{n} = {parent}.addChild("{n}", {b}, {t});')
        out.append(f'        return TexturedModelData.of(data, {self.w}, {self.h});')
        out.append('    }')
        return '\n'.join(out)

    # ---- as the preview draws it
    def tree(self, pose=None):
        pose = pose or {}
        def node(n):
            p = self.parts[n]
            q = pose.get(n, {})
            quads = []
            for (name, at, size, (u, v), g, mirror) in p['boxes']:
                x0, y0, z0 = at[0] - g, at[1] - g, at[2] - g
                x1, y1, z1 = at[0] + size[0] + g, at[1] + size[1] + g, at[2] + size[2] + g
                w, h, d = size
                if mirror:
                    x0, x1 = x1, x0
                U = lambda a: a / self.w
                V = lambda a: a / self.h
                def quad(a, b, c, e, u0, v0, u1, v1):
                    quads.append([[*a, U(u1), V(v0)], [*b, U(u0), V(v0)], [*c, U(u0), V(v1)], [*e, U(u1), V(v1)]])
                quad((x1, y0, z1), (x0, y0, z1), (x0, y0, z0), (x1, y0, z0), u + d, v, u + d + w, v + d)
                quad((x1, y1, z0), (x0, y1, z0), (x0, y1, z1), (x1, y1, z1), u + d + w, v + d, u + d + w + w, v)
                quad((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0), u, v + d, u + d, v + d + h)
                quad((x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0), u + d, v + d, u + d + w, v + d + h)
                quad((x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1), u + d + w, v + d, u + d + w + d, v + d + h)
                quad((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1), u + d + w + d, v + d, u + d + w + d + w, v + d + h)
            rot = [p['rot'][i] + math.radians(q.get('rot', (0, 0, 0))[i]) for i in range(3)]
            piv = [p['pivot'][i] + q.get('move', (0, 0, 0))[i] for i in range(3)]
            return {'name': n, 'pivot': piv, 'rot': rot, 'scale': list(q.get('scale', (1, 1, 1))), 'visible': q.get('show', True), 'quads': quads, 'children': [node(c) for c in self.order if self.parts[c]['parent'] == n]}
        return {'name': 'root', 'pivot': [0, 0, 0], 'rot': [0, 0, 0], 'scale': [1, 1, 1], 'visible': True, 'quads': [], 'children': [node(n) for n in self.order if self.parts[n]['parent'] is None]}


# ================================================================== dust
DUST = cols('453f4c', '5f5966', '7c7680', '9b959b', 'b9b3b5', 'd3cecc')
m = Model('dust', 64, 64)
m.part('body', None, (0, 24, 0))
m.box('body', 'core', (-5, -9, -5), (10, 8, 10), DUST, fur(3, 0.20), round=0.10)
m.box('body', 'brow', (-4, -11, -4), (8, 2, 7), DUST, fur(2, 0.20), light=0.05)
m.box('body', 'left', (4, -7.5, -3), (3, 5, 6), DUST, fur(3, 0.20), light=-0.03)
m.box('body', 'right', (-7, -6.5, -2), (3, 5, 6), DUST, fur(3, 0.20), light=0.0)
m.box('body', 'rump', (-3, -7, 4), (7, 5, 3), DUST, fur(3, 0.20), light=-0.05)
m.box('body', 'foot', (-4, -1.5, -4.5), (8, 1, 8), DUST, fur(2, 0.14), light=-0.12)
# wisps that stand off it all round: thin sheets, full of holes
m.box('body', 'wisp_x', (-8, -11.5, 0), (16, 12, 0), DUST, fur(2, 0.24), light=0.06)
m.box('body', 'wisp_z', (0, -11.5, -7.5), (0, 12, 15), DUST, fur(2, 0.24), light=0.02)
m.part('ear_l', 'body', (2.0, -10.5, -0.5), (-14, 0, 14))
m.box('ear_l', 'ear', (-1.5, -8, -1), (3, 9, 2), DUST, fur(3, 0.20), light=0.04)
m.part('ear_r', 'body', (-2.0, -10.5, -0.5), (-20, 0, -18))
m.box('ear_r', 'ear_', (-1.5, -8, -1), (3, 9, 2), like='ear', mirror=True)


@m.paint
def _(s, v):
    for n in ('wisp_x', 'wisp_z'):
        for f in ('front', 'back') if n == 'wisp_x' else ('left', 'right'):
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    cx, cy = (x - (fw - 1) / 2) / (fw / 2), (y - fh * 0.55) / (fh / 2)
                    q = math.hypot(cx, cy)
                    if q < 0.72 or _hash(x // 2, y, 5) < (q - 0.55) * 1.9 or _hash(x, y // 2, 9) < 0.34:
                        s.px[fx + x, fy + y] = (0, 0, 0, 0)
    # what has been caught in it: a red thread, a hair, a bead
    red = D('red')
    for i, (x, y) in enumerate([(1, 5), (2, 5), (3, 6), (4, 6), (5, 5), (6, 5)]):
        s.put('core', 'left', x, y, red[2 + i % 2])
    for x, y in ((7, 1), (8, 2), (8, 3), (9, 4)):
        s.put('core', 'back', x, y, rgb('3a3038'))
    s.put('brow', 'top', 5, 4, D('blue')[3]); s.put('brow', 'top', 6, 4, D('blue')[2])
    # sockets for its eyes; what shines in them is on the layer that shines
    for x in (2, 6):
        s.rect('core', 'front', x, 2, 2, 3, cols('1c1822', '28222e'))
        s.tone('core', 'front', x, 1, 0.12); s.tone('core', 'front', x + 1, 1, 0.12)
    for x in range(3, 7):
        s.put('core', 'front', x, 6 if x in (4, 5) else 5 + (0 if x in (4, 5) else 0), rgb('2a2430') if x in (3, 6) else rgb('342c3a'))
    s.ragged('ear', 2, 4, top=True)


def dust_glow(sk):
    g = Skin(sk.w, sk.h); g.boxes = dict(sk.boxes)
    for x in (2, 6):
        for dx in range(2):
            g.put('core', 'front', x + dx, 2, rgb('fff2c8')); g.put('core', 'front', x + dx, 3, rgb('ffd98a'))
        g.put('core', 'front', x + (1 if x == 2 else 0), 3, rgb('5a3a20'))
        g.put('core', 'front', x, 4, rgb('c98a4a', 200)); g.put('core', 'front', x + 1, 4, rgb('c98a4a', 200))
    return g


m.glow = dust_glow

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
m.part('pair', None, (0, 24, 0))
m.box('pair', 'roll', (-6, -8, -5), (12, 8, 10), main, thread(2, 0.07), round=0.06)
m.box('pair', 'turned', (-6.5, -8.5, -2), (13, 9, 5), other, cloth(1.6, 0.13))
m.box('pair', 'peep', (-3, -4, -8), (6, 4, 4), other, thread(2, 0.07))


def sock_pattern(s, name, v, faces=('right', 'front', 'left', 'back', 'top')):
    a, b = D(SOCKS[v][0]), D(SOCKS[v][1])
    for f in faces:
        fx, fy, fw, fh = s.faces(name)[f]
        for y in range(fh):
            for x in range(fw):
                sx = s.strip_x(name, f, x) if f != 'top' else x
                hit = False
                if v == 0:
                    hit = y % 4 in (2, 3)
                elif v == 1:
                    q = ((sx + (3 if (y // 4) % 2 else 0)) % 6, y % 4)
                    hit = q in ((1, 1), (2, 1), (1, 2), (2, 2))
                elif v == 2:
                    q = (sx % 7, y % 6)
                    hit = q in ((3, 1), (2, 2), (3, 2), (4, 2), (3, 3))
                elif v == 3:
                    hit = (sx // 3 + y // 3) % 2 == 0
                elif v == 4:
                    hit = (y + (0, 1, 2, 2, 1, 0)[sx % 6]) % 5 in (0, 1)
                else:
                    q = (sx % 6, y % 6)
                    hit = q in ((1, 1), (3, 1), (1, 2), (2, 2), (3, 2), (2, 3))
                if hit:
                    s.set(fx + x, fy + y, s._lit(name, f, x, y, b))


@m.paint
def _(s, v):
    for n in ('foot', 'leg', 'end', 'roll'):
        sock_pattern(s, n, v)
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
    return [cols('1c2c5c', '2c4484', '4262ac', '6484c8'), cols('6a201c', '8e302a', 'ae4a3c', 'c86c58'), cols('1c2c5c', '2c4484', '4262ac', '6484c8')][v]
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
        m.box('head', 'brim', (-8, -9, -2.5), (16, 3, 5), BLACK, soft(6, 0.05), light=0.03)
        m.box('head', 'top', (-5.5, -12, -2), (11, 4, 4), BLACK, soft(6, 0.05), light=0.05)
        m.box('head', 'edge', (-8.5, -9.6, -3), (17, 1, 6), GOLD, plain, light=0.04)
        m.part('plume', 'head', (0, -12, -1), (0, 0, 0))
        m.box('plume', 'feather', (-1.5, -4, -1.5), (3, 5, 3), D('red'), fur(2, 0.16))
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
    # belts crossed on the breast, a row of buttons between them
    for i in range(13):
        for f, flip in (('front', False), ('back', True)):
            a = int(round(i * 7 / 12))
            for x in (a, 8 - a):
                s.rect('coat', f, x, i, 1, 1, WHITE)
                if x + 1 < 9:
                    s.rect('coat', f, x + 1 if x < 4 else x - 1, i, 1, 1, WHITE, -0.06)
    s.rect('coat', 'front', 3, 5, 3, 3, GOLD, 0.05)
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
        s.rect('brim', 'front', 7, 0, 2, 3, D('red'), 0.04)
    for y in range(8):
        for x in range(1, 6):
            if y in (2, 5):
                s.tone('pack', 'back', x, y, -0.18)
    if v == 1:
        # his paint has come off; what is under it is grey, and here and there rust
        rust = cols('5a2c18', '7c4222', 'a05c30', 'b87848')
        for n in ('coat', 'tails', 'sleeve', 'trouser', 'face', 'shako', 'crown'):
            for f, x, y, sx in list(s.each(n)):
                q = _smooth(sx, y, 77 + len(n), 3.2)
                if q > (0.70 if n != 'face' else 0.80):
                    s.rect(n, f, x, y, 1, 1, TINM, 0.02)
                elif q < 0.17:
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

# ================================================================== the bear
FUR = cols('6e4426', '8a5a34', 'a87446', 'c08e5c', 'd6aa7a', 'e8c69c')
PALE = cols('a8845c', 'c8a67c', 'e2c69c', 'f2dfbe', 'fcf0d8')
m = Model('bear', 128, 128)
m.part('body', None, (0, 24, 0))
m.box('body', 'trunk', (-9, -20, -6), (18, 20, 13), FUR, fur(4, 0.12), round=0.06)
m.box('body', 'belly', (-6, -17, -7.5), (12, 14, 2), PALE, fur(3, 0.10))
m.part('head', 'body', (0, -19, 0))
m.box('head', 'skull', (-9, -16, -7), (18, 16, 14), FUR, fur(4, 0.12), round=0.06)
m.box('head', 'snout', (-4.5, -8, -11), (9, 7, 5), PALE, fur(3, 0.08))
m.box('head', 'nose', (-2, -8.6, -12), (4, 3, 2), D('black'), plain, light=0.05)
for side, x in (('l', 5), ('r', -11)):
    m.box('head', 'ear_' + side, (x, -20, -2), (6, 6, 4), FUR, fur(3, 0.12), **({} if side == 'l' else {}))
for side, x, z in (('l', 9, -8), ('r', -9, 8)):
    m.part('arm_' + side, 'body', (x, -17, -1), (-32, 0, z))
    if side == 'l':
        m.box('arm_l', 'arm', (-1, -2, -3), (6, 14, 7), FUR, fur(4, 0.12))
        m.box('arm_l', 'paw', (-0.5, 11, -2.5), (5, 2, 6), PALE, fur(2, 0.08))
    else:
        m.box('arm_r', 'arm_', (-5, -2, -3), (6, 14, 7), like='arm', mirror=True)
        m.box('arm_r', 'paw_', (-4.5, 11, -2.5), (5, 2, 6), like='paw', mirror=True)
for side, x, y in (('l', 6, -14), ('r', -6, 14)):
    m.part('leg_' + side, 'body', (x, -4, -4), (0, y, 0))
    if side == 'l':
        m.box('leg_l', 'leg', (-3.5, -4, -12), (7, 8, 13), FUR, fur(4, 0.12))
        m.box('leg_l', 'sole', (-3, -3.5, -13), (6, 7, 1), PALE, fur(2, 0.08))
    else:
        m.box('leg_r', 'leg_', (-3.5, -4, -12), (7, 8, 13), like='leg', mirror=True)
        m.box('leg_r', 'sole_', (-3, -3.5, -13), (6, 7, 1), like='sole', mirror=True)
m.part('bow', 'body', (0, -19.5, -7))
m.box('bow', 'knot', (-1.5, -1.5, -1.5), (3, 3, 2), D('blue'), plain, light=0.04)
m.box('bow', 'wing_l', (1, -2.5, -1), (6, 5, 1), D('blue'), cloth(2.4, 0.14))
m.box('bow', 'wing_r', (-7, -2.5, -1), (6, 5, 1), like='wing_l', mirror=True)
m.box('body', 'band', (-7.5, -21, -6.5), (15, 2, 14), D('blue'), cloth(3, 0.10))


@m.paint
def _(s, v):
    # eyes of black glass, one of them a button sewn on later; a mouth in thread; a patch
    for x in (4, 12):
        for a in range(2):
            for b in range(3):
                s.put('skull', 'front', x + a, 7 + b, rgb('16121c'))
        s.put('skull', 'front', x, 7, rgb('f4f0f8'))
    br = D('brown')
    for (x, y) in ((11, 6), (12, 6), (13, 6), (14, 6), (11, 7), (14, 7), (11, 8), (14, 8), (11, 9), (14, 9), (11, 10), (12, 10), (13, 10), (14, 10), (12, 7), (13, 7), (12, 8), (13, 8), (12, 9), (13, 9)):
        s.put('skull', 'front', x, y, br[3] if (x, y) in ((11, 6), (12, 6), (11, 7)) else br[1] if (x, y) in ((14, 10), (13, 10), (14, 9)) else br[2])
    for (x, y) in ((12, 7), (13, 7), (12, 9), (13, 9)):
        s.put('skull', 'front', x, y, br[0])
    dk = rgb('4a2c1c')
    for (x, y) in ((4, 3), (4, 4), (4, 5), (3, 5), (2, 6), (5, 5), (6, 6)):
        s.put('snout', 'front', x, y, dk)
    p = D('red')
    for y in range(6):
        for x in range(6):
            s.rect('trunk', 'left', 3 + x, 9 + y, 1, 1, p if (x // 2 + y // 2) % 2 else D('white'))
    for i in range(0, 7, 2):
        for (x, y) in ((2 + i, 8), (2 + i, 15), (2, 8 + i), (9, 8 + i)):
            s.put('trunk', 'left', x, y, rgb('3a2a20'))
    for n in ('sole', 'paw'):
        f = 'front' if n == 'sole' else 'bottom'
        fx, fy, fw, fh = s.faces(n)[f]
        for y in range(1, fh - 1):
            for x in range(1, fw - 1):
                if (x in (1, fw - 2)) != (y in (1, fh - 2)):
                    s.tone(n, f, x, y, -0.10)
    for y in range(20):
        if y % 2 == 0:
            s.tone('belly', 'front', 6, y, -0.22)


# ================================================================== the clockwork car
m = Model('car', 160, 96)
RED = cols('6a1a20', '8f2a2a', 'b83e38', 'd65c4a', 'ec8468')
m.part('body', None, (0, 24, 0))
m.box('body', 'floor', (-12, -7, -25), (24, 3, 48), RED, plain)
m.box('body', 'bonnet', (-11, -14, -24), (22, 8, 16), RED, plain, light=0.03)
m.box('body', 'nose', (-9, -12, -27), (18, 7, 3), TINM, plain)
m.box('body', 'side_l', (9, -14, -9), (3, 8, 24), RED, plain)
m.box('body', 'side_r', (-12, -14, -9), (3, 8, 24), like='side_l', mirror=True)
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
m.box('wheel', 'tyre', (-2, -5, -5), (4, 10, 10), BLACK, plain, light=0.03)
m.box('wheel', 'hub', (-2.4, -2.5, -2.5), (5, 5, 5), TINM, plain, light=0.05)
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
    s.rect('side_l', 'left', 7, 0, 9, 8, w)
    for (x, y) in ((11, 1), (10, 2), (11, 2), (11, 3), (11, 4), (11, 5), (10, 6), (11, 6), (12, 6)):
        s.put('side_l', 'left', x, y, rgb('26242e'))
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
    for f in ('left', 'right'):
        fx, fy, fw, fh = s.faces('tyre')[f]
        for y in range(10):
            for x in range(10):
                q = math.hypot(x - 4.5, y - 4.5)
                if q > 5.4:
                    s.px[fx + x, fy + y] = (0, 0, 0, 0)
                elif q < 3.2:
                    s.px[fx + x, fy + y] = w[3 if q < 2.4 else 2]
        fx, fy, fw, fh = s.faces('hub')[f]
        for y in range(5):
            for x in range(5):
                if (x == 2 or y == 2) and (x, y) != (2, 2):
                    s.px[fx + x, fy + y] = TINM[1]
                if math.hypot(x - 2, y - 2) > 2.5:
                    s.px[fx + x, fy + y] = (0, 0, 0, 0)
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
m.box('wheel', 'disc', (-1.5, -8, -8), (3, 16, 16), D('red'), plain)
m.part('small', None, (0, 0, 0))
m.box('small', 'disc2', (-1.5, -5, -5), (3, 10, 10), D('red'), plain)
m.part('rod', None, (0, 0, 0))
m.box('rod', 'bar', (-0.5, -1, -13), (1, 2, 27), TINM, plain, light=0.08)
m.part('key', None, (13, -2, 4))
m.box('key', 'shaft', (0, -1, -1), (5, 2, 2), GOLD, plain)
m.box('key', 'bow', (4.5, -3, -6), (1, 6, 12), GOLD, plain, light=0.05)


def spoked(s, name, r):
    for f in ('left', 'right'):
        fx, fy, fw, fh = s.faces(name)[f]
        for y in range(fh):
            for x in range(fw):
                a, b = x - (fw - 1) / 2, y - (fh - 1) / 2
                q = math.hypot(a, b)
                if q > r + 0.4:
                    s.px[fx + x, fy + y] = (0, 0, 0, 0)
                elif q > r - 1.2:
                    s.px[fx + x, fy + y] = TINM[2 + (y < fh / 2)]
                elif q > r - 2.4 or q < 2.2 or min(abs(a), abs(b), abs(abs(a) - abs(b)) * 0.7) < 0.7:
                    pass
                else:
                    s.px[fx + x, fy + y] = rgb('1c1a24')
    for f in ('front', 'back', 'top', 'bottom'):
        fx, fy, fw, fh = s.faces(name)[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = TINM[2]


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
    spoked(s, 'disc', 7.6); spoked(s, 'disc2', 4.6)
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
m.box('wheel', 'disc', (-1.5, -6, -6), (3, 12, 12), D('red'), plain)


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
    spoked(s, 'disc', 5.6)


m.variants = 3

# ================================================================== small toys
m = Model('yoyo', 32, 32)
m.part('disc', None, (0, 0, 0))
m.box('disc', 'half', (-3.5, -3.5, 0.5), (7, 7, 2), D('red'), plain, light=0.03)
m.box('disc', 'half2', (-3.5, -3.5, -2.5), (7, 7, 2), like='half')
m.box('disc', 'pin', (-1, -1, -0.5), (2, 2, 1), Wd('pine'), plain)


@m.paint
def _(s, v):
    w = D('white')
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('half')[f]
        for y in range(7):
            for x in range(7):
                q = math.hypot(x - 3, y - 3)
                if q > 3.9:
                    s.px[fx + x, fy + y] = (0, 0, 0, 0)
                elif 1.5 < q < 2.5:
                    s.rect('half', f, x, y, 1, 1, w)
                elif q < 0.6:
                    s.rect('half', f, x, y, 1, 1, GOLD, 0.15)


m = Model('top', 64, 32)
m.part('top', None, (0, 24, 0))
m.box('top', 'tip', (-1, -2, -1), (2, 2, 2), TINM, plain, light=0.05)
m.box('top', 'low', (-3, -4, -3), (6, 2, 6), D('blue'), plain)
m.box('top', 'mid', (-5, -6, -5), (10, 2, 10), D('red'), plain, light=0.02)
m.box('top', 'wide', (-6, -9, -6), (12, 3, 12), D('yellow'), plain, light=0.03)
m.box('top', 'cap', (-4, -10, -4), (8, 1, 8), D('red'), plain, light=0.04)
m.box('top', 'stem', (-1, -15, -1), (2, 5, 2), Wd('pine'), plain, light=0.03)


@m.paint
def _(s, v):
    # rings, which run together as it spins
    for x in range(12):
        for y in range(12):
            q = math.hypot(x - 5.5, y - 5.5)
            if q > 6.6:
                s.put('wide', 'top', x, y, (0, 0, 0, 0)); s.put('wide', 'bottom', x, y, (0, 0, 0, 0))
            elif 4.8 < q < 5.8 and (int(math.degrees(math.atan2(y - 5.5, x - 5.5))) // 45) % 2:
                s.rect('wide', 'top', x, y, 1, 1, D('blue'))
    for f, x, y, sx in list(s.each('wide')):
        if y == 1:
            s.rect('wide', f, x, y, 1, 1, D('blue') if sx % 6 < 3 else D('white'))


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
        for f, x, y, sx in list(s.each(n)) + ([(('top'), x, y, x) for x in range(s.boxes[n][3]) for y in range(s.boxes[n][5])] if n != 'ear' else []):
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
m.box('lid', 'mirror', (-13, 0, -16), (26, 0, 14), cols('9ab4c8', 'bcd2e0', 'dcecf4'), plain)
m.part('dancer', 'body', (0, -12, 1))
m.box('dancer', 'stand', (-3, -1, -3), (6, 1, 6), GOLD, plain, light=0.05)
m.box('dancer', 'skirt', (-3, -6, -3), (6, 2, 6), D('pink'), cloth(1.5, 0.12), light=0.05)
m.box('dancer', 'legs', (-0.5, -4.5, -0.5), (1, 4, 1), D('white'), plain)
m.box('dancer', 'bodice', (-1, -9, -0.5), (2, 3, 1), D('pink'), plain)
m.box('dancer', 'head', (-1, -11.5, -1), (2, 2, 2), TIN_FACE, plain)
m.box('dancer', 'arms', (-2.5, -13, -0.5), (5, 1, 1), TIN_FACE, plain)
m.box('dancer', 'hair', (-1, -12, -0.6), (2, 1, 2), D('brown'), plain, grow=0.2)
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

/** Written by tools/bed_mobs.py, which draws the skins as well: the forms of whoever moves in the chapter. Not to be edited by hand. */
final class BedForms {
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
            s.save(f'entity/bed/{name}' + (f'_{v}' if getattr(m, 'variants', 1) > 1 else '') + '.png')
            n += 1
        if hasattr(m, 'glow'):
            m.glow(m.skin(getattr(m, 'variants', 1) - 1)).save(f'entity/bed/{name}_glow.png')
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
        tex = [(m.skin(v).img, False)] + ([(m.glow(m.skin(v)).img, True)] if hasattr(m, 'glow') and v == getattr(m, 'variants', 1) - 1 else [])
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


SCALE = {'engine': 4, 'wagon': 4, 'car': 5, 'bear': 5, 'tin': 6, 'captain': 6, 'branch': 4, 'musicbox': 7, 'sock': 7}
H = {'show': False}
POSES = {
    'sock': [{'length': {'move': (0, 0, 9)}, 'tail': {'move': (0, 0, 20)}, 'pair': {'move': (26, 0, 0)}, 'jaw': {'rot': (14, 0, 0)}}],
    'tin': [{'arm_r': {'rot': (-52, 0, 0)}, 'rifle': {'rot': (52, 0, 0)}, 'arm_l': {'rot': (-60, 24, 0)}, 'spring': H}, {'arm_r': {'rot': (-80, 0, 0)}, 'rifle': {'rot': (80, 0, 0)}, 'arm_l': {'rot': (-80, 30, 0)}, 'leg_l': {'rot': (40, 0, 0)}, 'leg_r': {'rot': (-40, 0, 0)}, 'key': H}],
    'captain': [{'arm_r': {'rot': (0, 0, 8)}, 'arm_l': {'rot': (0, 0, -8)}}],
    'car': [{'wheel': {'move': (12, 19, -16)}}],
    'engine': [{'wheel': {'move': (13, 16, 6)}, 'small': {'move': (13, 19, -22)}, 'rod': {'move': (15, 16, 6)}}],
    'wagon': [{'wheel': {'move': (13, 18, -18)}}],
}

if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'look':
        look(sys.argv[2], sys.argv[3:] or list(MODELS))
    else:
        write_java()
        skins()
