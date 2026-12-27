"""The fallen whale, made as the game would make it: bones in texels of a quarter of a block (DeepRenderers.Whale draws them four times as large as they are told here), and on them a garden of ordinary plants,
as the mooshroom carries its mushrooms: each two planes that cross, a texel to a sixteenth.
    python3 tools/deep_whale.py              its geometry into FallenWhaleModel.java, its two skins and what of them shines
    python3 tools/deep_whale.py look out.png"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from deep_plain import *
from deep_plain import _hash
from PIL import Image

BONE = T('6d6880', '928da0', 'b7b3bd', 'd6d3d4', 'edeae2')
SILT = T('4f7a70', '7aa090', 'a5c2ae')
MOSS = T('134347', '1e5f5f', '2f7f76', '4c9f8b', '78c0a2')
HORN = T('3a3436', '5a504e', '7c706a')
HOLE, STAR, EMBER = rgb('0c0f1a'), T('a6c6f2', 'e6f2ff'), T('e8842a', 'ffd87a')
RIBS = 5

m = Great('FallenWhaleModel', 128, 64)
m.note('the spine: it sinks from the shoulders to the head, runs level over the ribs and goes down into the silt at the tail')
HIGH = (-27, -30, -32, -33.2, -34, -34, -33.2, -31.2, -27.2, -20.8, -12.4, -2.8, 7.2, 16.8, 25.2, 32, 37.2)
PITCH = (10, 7, 4, 3, 0, -3, -7, -13, -21, -27, -30, -31, -30, -27, -22, -17, -13)
for i, (y, p) in enumerate(zip(HIGH, PITCH)):
    w = 4 if i < 11 else 3 if i < 14 else 2; up = 4 if i < 8 else 3 if i < 11 else 2 if i < 14 else 1; out = 0 if i > 14 or i < 9 and i % 2 == 0 else 10 if i < 9 else 8 if i < 11 else 6 if i < 13 else 5
    n = 'bone%d' % i
    m.part(n, None, (0, y / 4, round(-18 + 4.2 * i, 2)), (p, 0, 0))
    m.box(n, 'body%d' % w if 'body%d' % w not in m.at else 'body_' + n, (-w / 2, 0, -2), (w, w, 3), **({'like': 'body%d' % w} if 'body%d' % w in m.at else {}))
    m.box(n, 'spine%d' % up if 'spine%d' % up not in m.at else 'spine_' + n, (-0.5, -up, -1), (1, up + 1, 2), **({'like': 'spine%d' % up} if 'spine%d' % up in m.at else {}))
    if out:
        m.box(n, 'cross%d' % out if 'cross%d' % out not in m.at else 'cross_' + n, (-out / 2, 1, -1), (out, 1, 2), **({'like': 'cross%d' % out} if 'cross%d' % out in m.at else {}))
m.note('five pairs of ribs, each of four lengths that bow out and in again; one of them is broken')
for i, (y, z, a, b, yaw) in enumerate(((-5.25, -18, 5, 6, -6), (-6.5, -9.6, 6, 7, -2), (-7, -1.2, 7, 7, 1), (-6.8, 7.2, 6, 7, 5), (-5.3, 15.6, 5, 6, 8))):
    for side, s in SIDES:
        long, up = (a, b, b, b), '%s_rib%d' % (side, i)
        for k, (q, roll) in enumerate(zip('abcd', (-6, 47, 40, 30))):
            if i == 3 and s < 0 and k > 1:
                break
            n, L = up + q, long[k] + 1
            m.part(n, up + 'abcd'[k - 1] if k else None, (long[k - 1] * s, 0, 0.06 if k % 2 else -0.06) if k else (1.5 * s, y, z), (0, yaw * s if not k else 0, roll * s))
            m.box(n, 'rib%d' % L if 'rib%d' % L not in m.at else 'rib_' + n, (-1 if s > 0 else 1 - L, -1, -1), (L, 2, 2), **dict({'mirror': True} if s < 0 else {}, **({'like': 'rib%d' % L} if 'rib%d' % L in m.at else {})))
m.part('broken', None, (-15, 11, 9), (0, 38, 4)); m.box('broken', 'broken', (-4, -1, -1), (8, 2, 2), like='rib8')
m.note('the skull, its snout let down into the silt; the two long bones of the jaw lie before it as they fell open')
m.part('skull', None, (0, -4, -20), (15, 0, 0))
m.box('skull', 'skull', (-7, -5, -10), (14, 7, 10)); m.box('skull', 'brow', (-8, -6, -10), (16, 2, 6)); m.box('skull', 'crest', (-2, -8, -9), (4, 2, 7)); m.box('skull', 'nape', (-6, -4, 0), (12, 3, 2))
m.box('skull', 'snout', (-5, -2, -22), (10, 4, 13)); m.box('skull', 'ridge', (-1, -3, -22), (2, 1, 12)); m.box('skull', 'tip', (-3, -1, -29), (6, 3, 8))
m.pair('cheek', 'skull', (6, 1, -10), (0, 0, 0), [('cheek', (0, 0, 0), (2, 2, 9))])
m.pair('jaw', None, (7.5, 12, -23), (0, 10, 0), [('jaw', (-1, -2, -23), (2, 2, 24)), ('hinge', (-2, -5, -2), (3, 4, 3))])
m.note('what is left of the sieve it sang through')
m.pair('comb', 'skull', (4.5, 2, -10), (0, 0, -6), [('comb', (0, 0, -11), (0, 4, 11))])
m.pair('combfore', 'skull', (2.6, 2, -22), (0, 0, -6), [('combfore', (0, 0, -6), (0, 3, 6))])
m.note('the hands: a shoulder blade, an arm, and four long fingers spread on the ground; and the flukes, a fan of bones to either side')
m.pair('blade', None, (4.5, -5.5, -13.5), (0, 11, 54), [('blade', (0, -1, -3), (7, 1, 6))])
m.pair('arm', None, (12, 3, -14), (0, 14, 54), [('arm', (0, -1, -1), (8, 2, 2))])
for i, (n, yaw) in enumerate(((13, -43), (15, -20), (14, 3), (11, 26))):
    m.pair('finger%d' % i, None, (16.5 + 0.3 * i, 11.25 + 0.03 * i, -14 + 1.1 * i), (0, yaw, 0), [('finger%d' % i, (0, -0.5, -0.5), (n, 1, 1))])
for i, (n, yaw) in enumerate(((13, 3), (12, -17), (9, -36), (6, -54))):
    m.pair('fluke%d' % i, None, (0, 11.1 - 0.05 * i, 52), (0, yaw, 0), [('fluke%d' % i, (0, -0.5, -0.5), (n, 1, 1))])
m.note('moss along the back and on the brow')
m.part('moss', None, (0, -8.8, 0), (-1, 0, 0)); m.box('moss', 'moss', (-3, -0.5, -12), (6, 2, 17)); m.box('moss', 'moss_', (-2, -0.4, 5), (4, 2, 13))
m.box('skull', 'moss_brow', (-6, -7, -9), (12, 2, 6))

# ------------------------------------------------------------------ the garden: told a texel to a sixteenth
g_ = Great('FallenWhaleModel', 64, 64)


def crossed(part, name, at=(0, 0)):
    """A plant: two planes that cross, as every plant of the game is; each of the kind has the picture of the first."""
    for k, (a, size) in enumerate((((at[0] - 8, -16, at[1]), (16, 16, 0)), ((at[0], -16, at[1] - 8), (0, 16, 16)))):
        n = name + 'zx'[k]
        g_.box(part, n if n not in g_.at else '%s_%s_%d_%d' % (n, part, at[0], at[1]), a, size, **({'like': n} if n in g_.at else {}))


g_.note('where grass of the deep is planted on a rib: a clump of it, high and alight')
for i, (y, z) in enumerate(((-30, -72), (-35, -38.4), (-37, -4.8), (-36.2, 28.8), (-30.2, 62.4))):
    g_.part('tuft%d' % i, None, (0, y + 1, z))
    for at in ((0, 0), (9, 5), (-9, -4)):
        crossed('tuft%d' % i, 'grass', at)
g_.note('and what grows there by itself')
for i, (x, y, z) in enumerate(((6, -37, -20), (-6, -37, 12), (4, -36, 44), (-12, -40, -98), (12, -36, -112))):
    g_.part('sprig%d' % i, None, (x, y, z)); crossed('sprig%d' % i, 'young')
g_.note('when it sings the garden flowers')
for i, (x, y, z) in enumerate(((8, -36, -52), (-8, -37, -24), (8, -37, 4), (-6, -36, 34), (6, -33, 56), (-18, -40, -104), (18, -38, -94))):
    g_.part('bloom%d' % i, None, (x, y, z)); crossed('bloom%d' % i, 'bloom')
g_.note('weed that hangs from the ribs')
for i, (x, y, z) in enumerate(((42, -18, -38.4), (-38, -20, -4.8), (48, -10, 28.8), (-48, -6, -38.4), (26, -26, 62.4), (-28, -26, 28.8))):
    g_.part('weed%d' % i, None, (x, y, z)); g_.box('weed%d' % i, 'weed' if not i else 'weed_%d' % i, (-4, 0, 0), (8, 24, 0), **({'like': 'weed'} if i else {}))


@m.body
def _(f, g, v):
    star = shine(g, STAR + EMBER)

    def bone(n, base=3):
        own = _own_(n)

        def h(t):
            c = t.fx + 40 * 'top bottom right front left back'.split().index(t.face)
            q = _hash(c // 2, t.fy // 2, own); b = base + (1 if t.face == 'top' else -1 if t.face == 'bottom' else 0) + (1 if q > 0.86 else -1 if q < 0.2 else 0)
            # (a star here and there: it is a whale of the sky)
            if t.face in ('left', 'right', 'front', 'top') and _hash(c, t.fy, own + 9) > 0.972 and 0 < t.fx < t.fw - 1:
                return STAR[0]
            return BONE[max(0, min(4, b))]
        return h
    names = [n for n in f.first if not n.startswith(('moss', 'comb'))]
    for n in names:
        f.over(star(bone(n)), [n])
    # green where it lies in the silt
    f.over(lambda t: SILT[2 if t.face == 'top' or _hash(t.fx // 2, t.fy, 5) > 0.7 else 1 if t.face != 'bottom' else 0], ['jaw', 'finger0', 'finger1', 'finger2', 'finger3', 'fluke0', 'fluke1', 'fluke2', 'fluke3'])
    f.over(lambda t: BONE[3 if t.face == 'top' else 2] if t.lz < -14 and int(-t.lz) % 7 not in (0, 1) else None, ['jaw'])
    f.over(lambda t: BONE[3 if t.face == 'top' else 2] if t.fx % 5 != 4 and t.lx < 9 else None, ['finger0', 'finger1', 'finger2', 'finger3', 'fluke0', 'fluke1', 'fluke2', 'fluke3'])
    # ends of the lengths of a rib are darker: there they were joined
    for n in names:
        if n.startswith('rib'):
            f.over(lambda t: BONE[1] if t.face in ('front', 'back', 'top') and t.fx in (0,) else None, [n])

    # the eye: a hole, and deep in it a light
    def socket(t):
        if t.face not in ('left', 'right'):
            return None
        y, z = int(math.floor(t.ly)) + 3, int(math.floor(t.lz)) + 8
        if 0 <= y < 4 and 0 <= z < 4:
            return None if y in (0, 3) and z in (0, 3) else HOLE if y in (0, 3) or z in (0, 3) else EMBER[1 if (y, z) == (1, 1) else 0]
        return BONE[1] if y == -1 and 0 <= z < 4 or y == 4 and 0 < z < 3 else None
    f.over(star(socket), ['skull'])
    f.over(lambda t: HOLE if t.face == 'top' and int(t.lz) in (-21, -20) and t.fx in (3, 6) else BONE[1] if t.face == 'top' and int(-t.lz) % 5 == 0 and t.fx in (2, 7) else None, ['snout'])
    f.over(lambda t: BONE[2] if t.face == 'top' and t.fx % 4 == 3 else None, ['brow'])

    def comb(t):
        # a sieve: threads of every length
        z = t.fx; n = t.fh - (1 + int(_hash(z, 3, 17) * 2.99))
        return 'clear' if t.fy > n or z % 2 and t.fy > 0 else HORN[2 if t.fy == 0 else 1 if t.fy < 2 else 0]
    f.over(comb, ['comb', 'combfore'])

    def moss(t):
        if t.face == 'bottom':
            return 'clear'
        c = int(t.lx + t.lz + 60)
        if t.face != 'top':
            return 'clear' if t.fy == 1 and _hash(c, 1, 23) > 0.45 else MOSS[2 if t.fy == 0 else 1]
        q = _hash(t.fx // 2, t.fy // 2, 29)
        return MOSS[4 if q > 0.88 else 3 if q > 0.6 else 1 if q < 0.16 else 2]
    f.over(moss, ['moss', 'moss_', 'moss_brow'])
    # and it has crept down from there over the brow and the snout
    f.over(lambda t: MOSS[2 + (t.fy % 2)] if t.face in ('front', 'left', 'right') and t.fy < 1 + int(_hash(t.fx // 2, 7, 31) * 2.6) and _hash(t.fx // 3, 5, 33) > 0.42 else None, ['brow'])
    f.over(lambda t: MOSS[2 + ((t.fx + t.fy) % 3 == 0)] if t.face == 'top' and _hash(t.fx // 3, t.fy // 3, 37) > 0.80 else None, ['snout'])


def _own_(name):
    return sum(ord(c) * (i + 3) for i, c in enumerate(name.rstrip('0123456789'))) + 7


STAR_FLOWER = '''
.......w........
......wWw.......
...w..wWw..w....
..wWwwWyWwwWw...
...wWWyYyWWw....
..wWwwWyWwwWw...
...w..wWw..w....
......wWw.......
.......s........
.......s........
....l..s........
....Ll.s..l.....
.....Lls.lL.....
......lslL......
.......s........
.......s........'''.split()
HANGS = '''
...dd...
...dk...
.lldk...
lLL.kd..
.l..dk..
....dkl.
...dk.Ll
...dkLL.
..ldk...
.LLdk...
.l..dk..
....dkl.
....dkLl
...dk.L.
.lldk...
lLLdk...
....dk..
....dkl.
....dkLL
...dk...
..ldk...
..LLd...
....d...
....d...'''.split()


@g_.body
def _(f, g, v):
    own = lambda n: Image.open(os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'block', n + '.png')).convert('RGBA')
    shines = lambda c: min(c[:3]) > 120

    def picture(im):
        def h(t):
            c = im.getpixel((t.fx, t.fy))
            if c[3] < 10:
                return 'clear'
            if shines(c):
                g.px[t.u, t.v] = tuple(int(q * 0.62) for q in c[:3]) + (255,)
            return c[:3] + (255,)
        return h
    for name, n in (('grass', 'deep_grass_3'), ('young', 'deep_grass_2')):
        for k in 'zx':
            f.over(picture(own(n)), [name + k])
    inks = {'w': rgb('9cc0f0'), 'W': rgb('e8f4ff'), 'y': rgb('f8cc66'), 'Y': rgb('fff3b0'), 's': MOSS[1], 'l': MOSS[2], 'L': MOSS[3]}
    for k in 'zx':
        f.over(shine(g, [inks[q] for q in 'wWyY'])(lambda t: 'clear' if STAR_FLOWER[t.fy][t.fx] == '.' else inks[STAR_FLOWER[t.fy][t.fx]]), ['bloom' + k])
    leaf = {'d': MOSS[1], 'k': MOSS[0], 'l': MOSS[2], 'L': MOSS[3]}
    f.over(lambda t: 'clear' if HANGS[t.fy][t.fx] == '.' else leaf[HANGS[t.fy][t.fx]], ['weed'])


def every():
    m.write(); m.save('fallen_whale'); g_.write(into='garden'); g_.save('fallen_whale_garden')


def look(views, px, sings=True, bg=(38, 34, 56, 255)):
    """Both of them, as they are drawn over one another in the game."""
    sys.path.insert(0, os.path.join(HERE, 'preview'))
    from render import draw, quads
    import numpy as np
    hide = {} if sings else {n: {'show': False} for n in g_.parts if n.startswith(('bloom', 'tuft'))}
    ims = []
    a, b = m.dress(), g_.dress()
    w, h = max(a.img.width, b.img.width), a.img.height + b.img.height
    sheet, shine_ = Image.new('RGBA', (w, h)), Image.new('RGBA', (w, h))
    for q, y in ((a, 0), (b, a.img.height)):
        sheet.paste(q.img, (0, y)); shine_.paste(q.glow.img, (0, y))
    def lay(qs, size, y, by):
        return [(np.asarray(p, dtype=float) * by, np.array([[u * size[0] / w, (v * size[1] + y) / h] for u, v in uv])) for p, uv in qs]
    qs = lay(quads(m.tree()), a.img.size, 0, 4.0) + lay(quads(g_.tree(hide)), b.img.size, a.img.height, 1.0)
    for yaw, pitch in views:
        ims.append(draw(qs, [(sheet, False), (shine_, True)], yaw=yaw, pitch=pitch, px=px, bg=bg))
    return ims


if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'look':
        ims = look(((-35, 14), (-90, 4), (0, 30)), 3)
        w = max(i.width for i in ims); o = Image.new('RGB', (w, sum(i.height for i in ims))); y = 0
        for i in ims:
            o.paste(i.convert('RGB'), (0, y)); y += i.height
        o.save(sys.argv[2]); print(o.size, m.w, m.h, sum(len(p['boxes']) for p in m.parts.values()), 'bones', g_.w, g_.h, sum(len(p['boxes']) for p in g_.parts.values()), 'planes')
    else:
        every()
