"""The skins of those of the last two layers: python3 tools/deep3_mobs.py [names]     (Insomnia herself: deep3_giants.py)

Each of the five who wait has two: in colour, as they were, and white, as one finds them. The white one is not painted: it is the other, seen as if it had snowed on it for years."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from form import Form, Stuff, noise3, moved, FACES, read_model
from tone import lab
from px import rgb
from PIL import Image
from deep_mobs import BRASS, LEATHER, LEAD

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'entity', 'deep')
S = 'deep/client/model/StatueModels.java'
SKINS = {}


def skin(f):
    SKINS[f.__name__] = f
    return f


FACE = Stuff(('6a3a30', '94604c', 'bc8a6e', 'd9ae90', 'eecfb4', 'fae7d6'), n=11, round=0.6, contrast=0.8, grain=(3.0, 0.03), rise=0.05, shade=0.28, lift=0.06)
SNOW = [rgb(c) for c in ('8e99a8', 'a9b3c0', 'c2cad4', 'd6dce3', 'e6eaee', 'f2f4f5', 'fbfbf9')]


def cloth(*c, **kw):
    a = dict(n=11, round=0.55, contrast=0.95, grain=(3.0, 0.06), rise=0.08, shade=0.36, lift=0.0); a.update(kw)
    return Stuff(c, **a)


def whitened(f, name):
    """The same figure white: every colour gives way to how light it is, what looks up is thick with snow, and the eyes are blind."""
    img = Image.new('RGBA', (f.w, f.h), (0, 0, 0, 0)); laid = {}
    for part in f.geo:
        t = f.texels(part)
        deep = noise3(t.p, 3.0, 7)
        for i in range(len(t.u)):
            u, v = int(t.u[i]), int(t.v[i]); c = f.px[u, v]
            if not c[3]: continue
            up = -t.n[i][1]; L = lab(c)[0]
            x = 0.54 + (L - 0.5) * 0.62 + 0.26 * max(0.0, up) - 0.10 * max(0.0, -up) + (deep[i] - 0.5) * 0.10
            # the snow lies over the upper edges of what stands upright
            if abs(up) < 0.4 and t.fy[i] == 0: x += 0.22
            laid[u, v] = SNOW[int(max(0, min(len(SNOW) - 1, round(x * (len(SNOW) - 1)))))]
    for (u, v), c in laid.items(): img.putpixel((u, v), tuple(c[:3]) + (255,))
    img.save(os.path.join(OUT, name + '_white.png'), optimize=True)


def done(f, name):
    f.save(os.path.join(OUT, name + '.png')); whitened(f, name)


def read(cls):
    f = Form.read(S, cls); f.w, f.h = read_model(S, cls)[:2]
    return f


EYES = {'e': rgb('33241f'), 'w': rgb('f2ece2'), 'b': rgb('6b4a38'), 'l': 0.07, 'd': -0.06, 'r': rgb('d98c7c'), 'm': rgb('9c5148'), 'M': rgb('b9695c')}


def face(f, eye, rows, more=None):
    pal = dict(EYES); pal['i'] = rgb(eye); pal.update(more or {})
    f.stamp('head', 'front', 0, 0, rows, pal)


def hairline(t, a, b, low=3, front=1):
    """Hair on a head: at the back all of it, at the sides down to the ear, before only a fringe."""
    if t.face == 'back' or t.face == 'top': return a if (t.fx + t.fy * 3) % 5 else b
    if t.face in ('left', 'right'):
        back = t.fx if t.face == 'left' else t.fw - 1 - t.fx
        if t.fy < low + (2 if back > 3 else 0) or back > 5: return a if (t.fx + t.fy * 2) % 4 else b
    if t.face == 'front' and t.fy < front: return a if t.fx % 3 else b


@skin
def statue_girl():
    f = read('Girl')
    coat = cloth('5e1420', '8c2430', 'b83c40', 'd8625a', 'f09a84', 'fbd0b8')
    f.lay('.*', coat); f.lay('head$', FACE); f.lay(['right_leg', 'left_leg'], cloth('2a2230', '43384c', '62546c', '857690')); f.lay('scarf', cloth('c8a040', 'e4c468', 'f6e2a0', 'fdf4d2'))
    hair = cloth('4a2a14', '7a4a20', 'aa7432', 'd2a050', 'eec880', round=0.5); f.lay('plait', hair); f.lay('hat', cloth('b8c4c4', 'd6dedc', 'eef2ee', 'ffffff')); f.lay('spool', cloth('5a3c20', '8c6234', 'ba8c50', 'deb87c', grain=None))
    f.paint()
    face(f, '4a7a94', """
........
.bb..bb.
.wi..iw.
.ee..ee.
r......r
...dd...
..mMMm..
........
""")
    def g(t):
        if t.part.startswith('hat') and t.part != 'hat.1' and t.face not in ('top', 'bottom'):
            if t.fy == 3: return rgb('c04a48')
            if t.fy == 1 and t.fx % 3 == 1: return rgb('4a7a94')
        if t.part == 'hat.1': return 0.10 if (t.fx + t.fy) % 2 else -0.06
        if t.part.startswith('plait') and t.part.endswith('.1'): return rgb('4a7a94') if t.fy == 0 else None
        if t.part.startswith('plait'): return -0.12 if (t.fx + t.fy) % 2 else 0.05
        if t.part.startswith('scarf'): return rgb('4a7a94') if (t.fy + t.fx) % 5 == 0 else None
        if t.part == 'body' and t.face == 'front' and t.fx == 3: return rgb('fbe6c0') if t.fy in (1, 4, 7) else -0.10
        if t.part == 'body.2' and t.face not in ('top', 'bottom') and t.fy == t.fh - 1: return rgb('eef2ee')
        if t.part.endswith('arm.1'): return rgb('eef2ee')
        if t.part.endswith('leg.1'): return rgb('6a3a28') if t.fy else rgb('8a5236')
    f.over(g); f.over(lambda t: hairline(t, rgb('aa7432'), rgb('7a4a20')), 'head$'); done(f, 'statue_girl')


@skin
def statue_kite():
    f = read('Kite')
    f.lay('line', Stuff(('b8b0a0', 'e8e2d2'), n=3, round=0.0, contrast=0.0, grain=None, rise=0.0, shade=0.0)); f.lay('kite', cloth('8c2430', 'c04a48', 'e07a64', 'f6b088', round=0.0, contrast=0.2, shade=0.0, grain=(4.0, 0.05), lift=0.12))
    f.lay('tail', cloth('4a7a94', '7aa8b8', 'b0d2d6', round=0.0, contrast=0.1, shade=0.0, grain=None))
    f.paint()
    def g(t):
        if t.part == 'kite':
            x, y = t.fx - 6.5, t.fy - 6.5
            if max(abs(x), abs(y)) > 6: return rgb('8c2430')
            if x * y < 0: return rgb('f2dc9c') if (t.fx + t.fy) % 4 else rgb('e2c070')
        if t.part in ('kite.1', 'kite.2'): return rgb('a87c48') if (t.fx + t.fy) % 4 else rgb('7a5530')
        if t.part in ('tail', 'tail_b'):
            row = t.fy % 5
            if row in (1, 2, 3): return 'clear' if abs(t.fx - 1.5) > (1.6 if row != 2 else 0.6) else rgb('e07a64') if t.fy // 5 % 2 else rgb('f2dc9c')
            return rgb('e8e2d2') if t.fx == 1 else 'clear'
        if t.part == 'line': return 'clear' if t.fx else (rgb('f4efe2') if t.fy % 7 else rgb('d8d0bc'))
    f.over(g); done(f, 'statue_kite')


@skin
def statue_fisher():
    f = read('Fisher')
    f.lay('.*', cloth('1c2a30', '2e444a', '476268', '6a868a', '94aeac', 'c0d2ca')); f.lay(['head$', 'nose', 'right_fore$', 'left_fore$'], FACE); f.lay(['right_fore', 'left_fore'], cloth('1c2a30', '2e444a', '476268', '6a868a', '94aeac', 'c0d2ca'))
    f.lay('beard', cloth('6a6660', '948f86', 'bdb8ac', 'e2ded2', 'faf7ee')); f.lay(['cap', 'flap', 'collar'], cloth('4a3626', '6e5238', '967450', 'bc9a70', 'dec298'))
    f.lay('box', cloth('4a3420', '70522e', '9a7442', 'c09a60', 'dec08c', round=0.2)); f.lay(['bucket', 'bail'], LEAD.but(lift=0.12)); f.lay('rod', cloth('5a3c20', '8c6234', 'ba8c50', 'deb87c', grain=None))
    f.lay('shin', cloth('2a1c14', '463024', '644838', '86664e')); f.lay('thigh', cloth('2a2e38', '404654', '5c6474', '7c8696'))
    f.paint()
    face(f, '5a6e54', """
........
.bb..bb.
.ei..ie.
.dd..dd.
rl....lr
........
...mm...
........
""", {'b': rgb('bdb8ac')})
    def g(t):
        if t.part == 'box' and t.face not in ('top', 'bottom'): return -0.16 if t.fy in (3, 6) else 0.06 if t.fy == 4 else None
        if t.part == 'box.1' and t.face == 'top': return -0.12 if t.fy % 3 == 2 else None
        if t.part.startswith('bucket') and t.part != 'bucket.4': return -0.16 if t.fy in (2, 5) else 0.08 if t.fy == 0 else None
        if t.part == 'bucket.4': return -0.22
        if t.part == 'bail': return 'clear' if not (t.fy == t.fh - 1 or t.fx in (0, t.fw - 1) and t.fy >= 1) else rgb('8c98a4')
        if t.part == 'cap.1': return -0.05 if (t.fx * 2 + t.fy) % 3 else 0.06
        if t.part == 'beard': return -0.08 if (t.fx + t.fy) % 3 == 0 else None
        if t.part == 'body' and t.face == 'front': return rgb('2a1c14') if t.fx == 5 and t.fy % 3 == 1 else -0.12 if t.fx == 4 else None
        if t.part.endswith('fore.1'): return rgb('6e5238') if (t.fx + t.fy) % 4 else rgb('4a3626')
    f.over(g); f.over(lambda t: hairline(t, rgb('bdb8ac'), rgb('948f86'), 4, 0), 'head$'); done(f, 'statue_fisher')


@skin
def statue_woman():
    f = read('Woman')
    f.lay('.*', cloth('2c2036', '46344f', '66506c', '8a748c', 'b09cae')); f.lay('head$', FACE); f.lay('fur', cloth('8a7a70', 'b0a298', 'd2c8be', 'f0eae2')); f.lay('hair', cloth('2a1610', '4a281a', '6e4028', '945e3c'))
    f.lay(['hat', 'brim'], cloth('50565e', '727a84', '98a0a8', 'bcc4c8', 'dde2e2', round=0.45)); f.lay('case', cloth('4a2a18', '70421f', '9a6430', 'c08a4c', 'deb27a', round=0.25)); f.lay('shoe', cloth('140e14', '2a1e2a', '463444'))
    f.paint()
    face(f, '4e6a5c', """
........
........
.bb..bb.
.wi..iw.
.ee..ee.
rl....lr
...MM...
........
""", {'M': rgb('b03c44')})
    def g(t):
        if t.part == 'hat' and t.face not in ('top', 'bottom') and t.fy >= t.fh - 2: return rgb('46344f') if t.fy == t.fh - 1 else rgb('5a4664')
        if t.part == 'hat' and t.face == 'top': return -0.10 if 2 <= t.fx <= 5 and 2 <= t.fy <= 5 else None
        if t.part == 'case' and t.face in ('left', 'right'):
            if t.fx in (2, 9): return rgb('4a2a18')
            if t.fy in (0, t.fh - 1) or t.fx in (0, t.fw - 1): return -0.14
            if t.fy == 1 and t.fx in (3, 8): return rgb('f1d78f')
        if t.part == 'case' and t.face in ('front', 'back') and t.fy in (0, t.fh - 1): return -0.14
        if t.part == 'case.1': return rgb('2a1610')
        if t.part.startswith('coat') and t.face == 'front':
            m = t.fw // 2
            if t.fx == m: return -0.12
            if t.fx == m - 2 and t.fy % 4 == 1: return rgb('d2c8be')
        if t.part.endswith('arm.1') or t.part.endswith('fore.1'): return rgb('727a84')
        if t.part == 'left_fore.2': return rgb('dab65e') if t.face == 'back' or t.face == 'front' and t.fx in (1, 2) else rgb('70421f')
    f.over(g); f.over(lambda t: hairline(t, rgb('6e4028'), rgb('4a281a'), 4, 1), 'head$'); done(f, 'statue_woman')


@skin
def statue_lamplighter():
    f = read('Lamplighter')
    f.lay('.*', cloth('2a2620', '443e34', '625a4c', '867c6a', 'aea48e')); f.lay('head$', FACE); f.lay('apron', cloth('4a2e1a', '6e4828', '94683e', 'b88c5c')); f.lay('scarf', cloth('1a4a4a', '2e7270', '58a09a', '98ccc2')); f.lay('cap', cloth('1e2a3c', '324460', '4e6484', '7488a6'))
    f.lay('whiskers', cloth('5c4030', '86644a', 'b08c68', 'd4b48c')); f.lay('pole', cloth('4a3420', '70522e', '9a7442', 'c09a60', grain=None)); f.lay('lantern', BRASS); f.lay('leg', cloth('201c1c', '363030', '504848', '706868'))
    f.paint()
    face(f, '6a4a2a', """
........
........
.bb..bb.
.wi..iw.
rlddddlr
........
..mMMm..
........
""", {'b': rgb('86644a')})
    def g(t):
        if t.part == 'lantern' and t.face not in ('top', 'bottom'):
            return None if t.fx in (0, t.fw - 1) or t.fy in (0, t.fh - 1) else rgb('26303a') if (t.fx + t.fy) % 3 else rgb('3a4854')
        if t.part.startswith('pole') and t.part != 'pole': return rgb('bb9038') if t.fy % 2 else rgb('dab65e')
        if t.part == 'pole' and t.face not in ('top', 'bottom'): return -0.10 if t.fy % 9 == 4 else None
        if t.part == 'apron' and t.face == 'front': return -0.12 if t.fy == 6 or t.fy > 6 and t.fx in (1, 5) else None
        if t.part == 'cap.1': return rgb('1e2a3c')
        if t.part == 'whiskers': return 'clear' if t.face in ('front', 'top', 'bottom') and 2 <= t.fx <= 6 else -0.06 if (t.fx + t.fy) % 2 else None
        if t.part.endswith('arm.1') or t.part.endswith('fore.1'): return rgb('d9ae90')
        if t.part.startswith('scarf'): return rgb('98ccc2') if t.fx % 4 == 1 else None
    f.over(g); f.over(lambda t: hairline(t, rgb('b08c68'), rgb('86644a'), 3, 0), 'head$'); done(f, 'statue_lamplighter')


@skin
def statue_postman():
    f = read('Postman')
    f.lay('.*', cloth('121c3a', '1e3058', '304c7c', '4a6c9e', '7494be', 'a8c2dc')); f.lay('head$', FACE); f.lay(['strap', 'bag'], LEATHER.but(lift=0.10)); f.lay('letters', cloth('b8b0a0', 'd8d2c4', 'f0ece0', 'ffffff', grain=None)); f.lay('moustache', cloth('5c4030', '86644a', 'b08c68', round=0.3))
    f.lay('leg', cloth('12182a', '202a42', '32405e', '4a5a7a'))
    f.paint()
    face(f, '3e5c8a', """
........
........
.bb..bb.
.wi..iw.
rl....lr
........
...mm...
........
""", {'b': rgb('5c4030')})
    def g(t):
        if t.part == 'cap' and t.face == 'front' and (t.fy in (1, 2) and t.fx == 4 or t.fy == 1 and t.fx in (3, 5)): return rgb('dab65e')
        if t.part in ('cap', 'cap.1') and t.face not in ('top', 'bottom') and t.fy == t.fh - 1: return rgb('b8443c')
        if t.part == 'cap.2': return rgb('121c3a')
        if t.part == 'body' and t.face == 'front':
            if t.fx in (2, 6) and t.fy % 3 == 1: return rgb('f1d78f')
            if t.fx == 4: return -0.12
            if t.fy < 2 and 3 <= t.fx <= 5: return rgb('f0ece0')
        if t.part == 'body.1' and t.face not in ('top', 'bottom') and t.fy == t.fh - 1: return rgb('b8443c')
        if t.part.endswith('arm.1') or t.part.endswith('fore.1'): return rgb('d9ae90')
        if (t.part.endswith('right_arm') and t.fy == t.fh - 1 or t.part == 'left_fore' and t.fy == t.fh - 2) and t.face not in ('top', 'bottom'): return rgb('b8443c')
        if t.part == 'bag.1' and t.face in ('front', 'back') and t.fx == 5 and t.fy == t.fh - 1: return rgb('dab65e')
        if t.part == 'letters': return -0.14 if t.fx % 3 == 2 else None
        if t.part.startswith('leg') and t.part.endswith('.1'): return rgb('1a1210') if t.fy else rgb('32241e')
        if t.part.startswith('leg') and t.face in ('left', 'right') and t.fx == 1: return rgb('b8443c')
    f.over(g); f.over(lambda t: hairline(t, rgb('86644a'), rgb('5c4030'), 3, 0), 'head$'); done(f, 'statue_postman')


@skin
def thought():
    """A thought: as grey as the hour it comes at, but for its eye."""
    f = Form.read('deep/client/model/SmallModels.java', 'Thought')
    fur = cloth('231c33', '3e3552', '655b78', '93899f', 'c0b8c4', 'e4dde0', round=0.7, grain=(2.0, 0.10)); f.lay('.*', fur); f.lay('ball', cloth('b9acae', 'ddd4cd', 'f3ede2', 'fffcf4', round=0.2, shade=0.0, grain=None)); f.lay('iris', cloth('1f6d84', '37a0b0', '6bd0d2', 'b4f0e8', shade=0.0, grain=None))
    f.lay('lid', cloth('35203a', '523453', '735070', '967491', shade=0.0)); f.lay(['wing', 'tip', 'hind'], cloth('40324b', '5b4a63', '78667b', '988692', 'b8a9ab', 'd6cbc4', round=0.0, contrast=0.0, shade=0.0, rise=0.0, lift=-0.02, grain=(3.0, 0.10))); f.lay('feeler', cloth('7a5733', 'a87f4c', 'cfa96e', 'ead09a', shade=0.0)); f.lay(['tail', 'foot'], cloth('231c33', '3e3552', '655b78', '93899f'))
    f.paint()
    def g(t):
        if t.part == 'body' and t.face in ('left', 'right', 'back', 'top') and (t.fx * 3 + t.fy * 5) % 7 == 0: return 0.08
        if t.part == 'ball':
            if t.face != 'front': return rgb('35203a')
            if t.fx in (0, 5) and t.fy in (0, 5): return rgb('523453')
            if (t.fx, t.fy) in ((0, 2), (5, 3), (1, 4), (4, 1)): return rgb('dd9288')
        if t.part == 'iris': return rgb('0f0b16') if t.face == 'front' and t.fx == 1 and t.fy == 1 else rgb('f0fffb') if t.face == 'front' and t.fx == 0 and t.fy == 0 else None
        if t.part == 'lid': return rgb('1a1322') if t.face == 'front' and t.fy == t.fh - 1 else -0.10 if t.fy == 2 else None
        if t.part.startswith('feeler'): return None if t.fx == 2 or (t.fy + abs(t.fx - 2)) % 2 == 0 and abs(t.fx - 2) <= min(2, 1 + t.fy // 2) and t.fy < 7 else 'clear'
        if t.part.startswith(('wing', 'tip', 'hind')):
            x, z = abs(t.lx), t.lz
            if t.part.startswith('hind'):
                r = math.hypot(x - 2, z + 1)
                if r > 9.4 + 0.5 * math.sin(x * 2) or z > 8.6: return 'clear'
                return rgb('40324b') if r > 8.2 else -0.06 if int(math.atan2(z, x + 1) * 5) % 2 else None
            X = x + (9 if t.part.startswith('tip') else 0); lo, hi = -2.6 - 2.3 * math.sin(min(1.0, X / 13.0) * 1.6), 3.2 + 2.6 * math.sin(min(1.0, X / 9.0) * 1.7) - max(0.0, X - 9) * 0.95
            if z < lo or z > hi or X > 14.6: return 'clear'
            d = math.hypot(X - 8.4, z - 0.6)
            if d < 1.2: return rgb('0f0b16')
            if d < 2.1: return rgb('cfa96e')
            if d < 2.9: return rgb('2a2033')
            if z > hi - 1.1 or z < lo + 1.0: return 0.14
            return -0.07 if int(X * 1.3) % 4 == 0 else None
    f.over(g); f.save(os.path.join(OUT, 'thought.png'))


@skin
def tear():
    """A drop as large as a room for one: hardly any colour, brighter at its rim, with a window in it as drops have that are drawn."""
    f = Form.read('deep/client/model/SmallModels.java', 'Tear')
    w = cloth('8a5a2c', 'c08a4c', 'e2b878', 'f6dcaa', 'fff4d8', round=0.6, contrast=0.8, grain=(6.0, 0.06), shade=0.0, rise=0.2, lift=0.05); f.lay('.*', w); f.paint()
    def g(t):
        c = f.px[t.u, t.v]; edge = min(t.fx, t.fw - 1 - t.fx, t.fy, t.fh - 1 - t.fy)
        a = 118 if edge == 0 else 84 if edge < 3 else 52
        if t.face in ('front', 'left', 'right', 'back') and t.part == 'drop.1' and 4 <= t.fx <= 7 and 5 <= t.fy <= 12 and t.fx != 5 or t.part == 'drop.1' and t.face in ('front', 'left', 'right', 'back') and 9 <= t.fx <= 10 and 5 <= t.fy <= 7: return (255, 252, 236, 220)
        return (c[0], c[1], c[2], a)
    f.over(g); f.save(os.path.join(OUT, 'tear.png'))


if __name__ == '__main__':
    for n in sys.argv[1:] or list(SKINS): SKINS[n]()
