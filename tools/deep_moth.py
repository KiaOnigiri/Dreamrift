"""Insomnia, made as the game would make her: a texel of hers is a quarter of a block (InsomniaRenderer draws her four times as large as she is told here), a few boxes for her body, sheets for her wings, and on
those twenty large eyes, each of which counts for five of the hundred she has (Rig.java says where they are, for whoever has to know it without a picture).
    python3 tools/deep_moth.py              her geometry into InsomniaModel.java, her eyes into Rig.java, her skin
    python3 tools/deep_moth.py look out.png"""
import os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from deep_plain import *
from deep_plain import _hash

FUR = T('6a647c', '938da6', 'bab4c4', 'dcd6dc', 'f5f0ea')
PLUM = T('1c1226', '2e1e3c', '432d55', '5b4070', '775a8c', '9a7dac')
GOLD = T('7a4a12', 'b87a1c', 'e6ae34', 'ffdc6a')
LAMP = T('d68a1a', 'f8c33a', 'ffe873', 'fffbd0')
CYAN = T('1c6a86', '37b2d4', '9df0fa')
WHITE, BLACK, RED = rgb('f7f6ee'), rgb('0c0812'), rgb('c0483c')

# ------------------------------------------------------------------ her wings: from where to where they go in every column, from the shoulder outwards
WING = {'fore': dict(root=(4, -3, -2), cuts=(0, 10, 20, 30, 39, 47),
                     lead=(-3, -4, -4, -5, -5, -5, -6, -6, -7, -7, -7, -8, -8, -8, -9, -9, -9, -10, -10, -10, -10, -11, -11, -11, -11, -11, -11, -12, -12, -12, -12, -12, -12, -12, -12, -12, -12, -12, -12, -12, -11, -11, -11, -10, -10, -9, -7),
                     trail=(8, 9, 11, 12, 12, 13, 14, 14, 15, 15, 16, 16, 16, 16, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 17, 16, 16, 16, 15, 14, 14, 13, 12, 11, 11, 9, 8, 7, 5, 4, 1, -1, -4)),
        'hind': dict(root=(4, -2, 1), cuts=(0, 9, 18, 25, 32),
                     lead=(-1, -1, -1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 4, 4, 5, 5, 6, 7, 7, 8, 9, 10, 11, 13, 15),
                     trail=(16, 18, 20, 22, 23, 24, 25, 26, 27, 28, 28, 29, 30, 30, 30, 30, 30, 30, 30, 29, 29, 29, 28, 28, 27, 26, 25, 24, 23, 22, 20, 18))}
# her eyes: on which wing, how far out and how far back their middle is, and how wide they are
EYES = (('fore', 25, 4, 8), ('fore', 15, 3, 6), ('fore', 35, -3, 6), ('fore', 16, 11, 6), ('fore', 43, -5, 4), ('fore', 34, 8, 4),
        ('hind', 14, 17, 8), ('hind', 5, 15, 6), ('hind', 22, 19, 6), ('hind', 13, 26, 4))
EACH = 5                                                                # so many of the hundred each stands for
BALL = {8: '--gggg-- -gwwwwg- gwwwwwwg gwwwwwwg gwwwwwwg gwwwwwwg -gwwwwg- --gggg--'.split(), 6: '-gggg- gwwwwg gwwwwg gwwwwg gwwwwg -gggg-'.split(), 4: '-gg- gwwg gwwg -gg-'.split()}
IRIS = {8: ('ccCc', 'ckkC', 'ckkc', 'cccc'), 6: ('Ck', 'kk'), 4: ('k',)}


def strip(w, x):
    c = WING[w]['cuts']
    return max(k for k in range(len(c) - 1) if c[k] <= x)


m = Great('InsomniaModel', 128, 128)
m.note('the breast; from it hang the legs, and the wings go out from it')
m.part('thorax')
m.box('thorax', 'breast', (-4, -4, -4), (8, 7, 9))
m.note('a collar like the one of a dressing-gown')
m.part('neck', 'thorax', (0, 0, -4))
m.box('neck', 'collar', (-7, -7, -3), (14, 13, 3))
m.box('neck', 'cape', (-6, -6, 0), (12, 11, 3))
m.note('the head: a pale face, like that of an owl who has not slept')
m.part('head', 'neck', (0, 0, -3))
m.box('head', 'skull', (-5, -4, -6), (10, 8, 6))
m.box('head', 'nose', (-1, -1, -8), (2, 4, 2))
m.note('her own two eyes, which are never quite open and never quite shut')
m.pair('orb', 'head', (3, 0, -6), (0, 0, 0), [('orb', (-2, -2, -1), (4, 4, 1))])
m.pair('iris', 'orb', (0, 0, -0.25), (0, 0, 0), [('iris', (-1, -1, -1), (2, 2, 1))])
m.pair('over', 'orb', (0, -2, -0.5), (0, 0, 0), [('over', (-2, 0, -1), (4, 2, 1))])
m.pair('under', 'orb', (0, 2, -0.5), (0, 0, 0), [('under', (-2, -1, -1), (4, 1, 1))])
m.note('two tufts over them, and the feelers, each like a feather')
m.pair('horn', 'head', (4, -4, -3), (10, 0, 34), [('horn', (-1, -4, -1), (2, 5, 1))])
m.pair('feeler', 'head', (2, -4, -5), (34, -12, 26), [('feeler', (-2.5, -7, 0), (5, 7, 0))])
m.pair('feelerb', 'feeler', (0, -7, 0), (22, 0, 8), [('feelerb', (-2.5, -7, 0), (5, 7, 0))])
m.note('a watch on a chain about her neck: it stands at ten to four')
m.part('link0', 'neck', (0, 5, -3), (28, 0, 0)); m.box('link0', 'link', (-0.5, 0, 0), (1, 3, 0))
m.part('link1', 'link0', (0, 3, 0), (-20, 0, 0)); m.box('link1', 'link_', (-0.5, 0, 0), (1, 2, 0))
m.part('watch', 'link1', (0, 2, 0), (-8, 0, 0)); m.box('watch', 'watch', (-3, 0, -1), (6, 7, 1))
m.note('her belly, which shines like a lamp somebody has left on: fur, light, fur, light')
BELLY = ((8, 8), (8, 8), (6, 6), (6, 6), (4, 4))
for i, (w, h) in enumerate(BELLY):
    m.part('belly%d' % i, 'belly%d' % (i - 1) if i else 'thorax', (0, 0, 4 if i else 5), (-2, 0, 0))
    m.box('belly%d' % i, 'belly%d' % i, (-w / 2, -h / 2, 0), (w, h, 4))
m.part('brush', 'belly4', (0, 0, 4)); m.box('brush', 'brush', (-2, -2, 0), (4, 4, 4))
m.note('six legs: with these she holds on to a lid')
for i, (x, z, yaw) in enumerate(((3, -3, 34), (4, 0, 2), (3, 3, -34))):
    m.pair('thigh%d' % i, 'thorax', (x, 2, z), (0, yaw, -20), [('thigh', (0, -0.5, -0.5), (5, 1, 1))])
    m.pair('shin%d' % i, 'thigh%d' % i, (4.5, 0, 0), (0, 0, 74), [('shin', (0, -0.5, -0.5), (6, 1, 1))])
    m.pair('foot%d' % i, 'shin%d' % i, (6, 0, 0), (0, 0, 20), [('foot', (-0.5, -0.5, -1), (2, 1, 2))])
m.note('the wings, in strips that bend one after another; on each a rib along its fore edge, and the eyes')
for w, W in WING.items():
    c = W['cuts']
    for k in range(len(c) - 1):
        lo, hi = min(W['lead'][c[k]:c[k + 1]]), max(W['trail'][c[k]:c[k + 1]])
        m.pair('%s%d' % (w, k), '%s%d' % (w, k - 1) if k else 'thorax', (c[k] - c[k - 1], 0, 0) if k else W['root'], (0, 0, 0), [('%s%d' % (w, k), (0, 0, lo), (c[k + 1] - c[k], 0, hi - lo))])
        a, b = W['lead'][c[k]], W['lead'][c[k + 1] - 1]
        m.pair('%srib%d' % (w, k), '%s%d' % (w, k), (0, 0, a + 0.5), (0, math.degrees(math.atan2(a - b, c[k + 1] - c[k])), 0), [('%srib%d' % (w, k), (0, -0.5, -0.5), (c[k + 1] - c[k], 1, 1))])
    if w == 'hind':
        m.pair('train0', 'hind1', (4, 0, 27), (0, -6, 0), [('train0', (-2, 0, 0), (4, 0, 9))])
        m.pair('train1', 'train0', (0, 0, 9), (0, -4, 0), [('train1', (-1, 0, 0), (2, 0, 9))])
        m.pair('train2', 'train1', (0, 0, 9), (0, 3, 0), [('train2', (-3, 0, 0), (6, 0, 7))])
for i, (w, x, z, s) in enumerate(EYES):
    k = strip(w, x); g = len(IRIS[s]); o = x - WING[w]['cuts'][k]
    m.pair('look%d' % i, '%s%d' % (w, k), (o, 0, z), (0, 0, 0), [('look%d' % s, (-g / 2, -0.5, -g / 2), (g, 1, g))] if i in (0, 1, 4) else [])
    m.pair('lid%d' % i, '%s%d' % (w, k), (o, 0, z - s / 2), (0, 0, 0), [('lid%d' % s, (-s / 2, -0.5, 0), (s, 1, s))] if i in (0, 1, 4) else [])
    if i not in (0, 1, 4):
        # (as the first of its size)
        for side, sg in SIDES:
            m.box('look%d_%s' % (i, side), 'look%d%s%d' % (s, side, i), (-g / 2, -0.5, -g / 2), (g, 1, g), like='look%d' % s, mirror=sg < 0)
            m.box('lid%d_%s' % (i, side), 'lid%d%s%d' % (s, side, i), (-s / 2, -0.5, 0), (s, 1, s), like='lid%d' % s, mirror=sg < 0)
for p in m.parts.values():
    # (a lid lies over what looks out from under it)
    p['boxes'] = [(n, a, s, uv, 0.15 if n.startswith('lid') else 0.08 if n.startswith(('over', 'under')) else 0.0, q) for n, a, s, uv, g, q in p['boxes']]


def wing(w, first):
    """The sheet of a wing: plum, darker along its veins, a dark hem with pale spots, cut out in scallops; and the balls of the eyes."""
    W = WING[w]; n = len(W['lead'])
    balls = [(x, z, s) for q, x, z, s in EYES if q == w]

    def f(t):
        if t.face != 'top':
            return 'clear'
        x, z = first + int(math.floor(t.lx)), int(math.floor(t.lz))
        a, b = W['lead'][x], W['trail'][x]
        tip = n - 1 - x
        if z < a or z >= b or z == b - 1 and x % 3 == 0 or tip == 0 and z % 3 == 0:
            return 'clear'
        for ex, ez, s in balls:
            i, j = x - (ex - s // 2), z - (ez - s // 2)
            if 0 <= i < s and 0 <= j < s and BALL[s][j][i] != '-':
                return {'g': GOLD[2] if j else GOLD[3], 'w': WHITE}[BALL[s][j][i]]
        hem = min(b - 1 - z, tip * 2)
        if z == a:
            return FUR[2]
        if hem <= 1:
            return PLUM[0]
        if hem <= 3:
            return FUR[1] if (x + z) % 4 < 2 else PLUM[1]
        # the veins part from the shoulder outwards
        out = (z - a) / max(1.0, b - a)
        if any(abs(out - q) * (b - a) < 0.5 for q in (0.28, 0.55, 0.80)):
            return PLUM[1]
        h = _hash(x // 2, (z + x // 2 % 2) // 2, 7 if w == 'fore' else 9)
        return PLUM[4 if h > 0.80 else 2 if h < 0.25 else 3]
    return f


@m.body
def _(f, g, v):
    g.boxes = dict(f.boxes)
    f.over(mottled('breast', FUR, 2, 0.24), ['breast'])

    def ruff(n, base):
        def h(t):
            # its edge is cut into locks, on the face of it and along its rim alike
            if t.face in ('front', 'back'):
                r = min(t.fx, t.fy, t.fw - 1 - t.fx, t.fh - 1 - t.fy); at = t.fx if t.fy in (0, t.fh - 1) else t.fy + 50
                if r == 0 and (at % 3 == 1 or t.fx in (0, t.fw - 1) and t.fy in (0, t.fh - 1)):
                    return 'clear'
                return FUR[min(4, base + (0 if r == 0 else 1 if r == 1 else 2))] if (at + r) % 3 else FUR[max(0, base + min(r, 1) - 1)]
            at = t.fx if t.face in ('top', 'bottom') else t.fy + 50
            return 'clear' if at % 3 == 1 or t.face in ('left', 'right') and t.fy in (0, t.fh - 1) else FUR[base + (1 if t.face == 'top' else 0)]
        return h
    f.over(ruff('collar', 2), ['collar']); f.over(ruff('cape', 1), ['cape'])
    # the face: a mask of plum about each eye, pale between and about them
    f.over(mottled('skull', FUR, 3, 0.16), ['skull'])
    f.over(card('fffffffFff fppppppppf pppppppppp pppppppppp pppppppppp pppppppppp fppppppppf ffffffffff'.replace('F', 'f'), {'f': FUR[3], 'p': PLUM[3]}), ['skull'])
    f.over(card(['..........', '.PPP..PPP.', '..........', '..........', '..........', '..........', '.ddd..ddd.', '..........'], {'P': PLUM[4], 'd': PLUM[1]}), ['skull'])
    f.over(lambda t: GOLD[{'front': 2 - (t.fy == 3) + (t.fy == 0), 'top': 3, 'bottom': 0}.get(t.face, 1)], ['nose'])
    f.over(shine(g, ())(lambda t: WHITE if t.face == 'front' and t.fy < 3 else RED if t.face == 'front' and t.fx in (0, 3) else FUR[3]), ['orb'])
    f.over(lambda t: CYAN[2] if t.face == 'front' and (t.fx, t.fy) == (0, 0) else CYAN[1] if t.face != 'front' or t.fy == 0 else BLACK, ['iris'])
    f.over(lambda t: PLUM[0] if t.face in ('front', 'bottom') and t.fy == t.fh - 1 else PLUM[4 if t.face == 'top' else 3], ['over'])
    f.over(lambda t: PLUM[2], ['under'])
    f.over(lambda t: FUR[3] if t.face not in ('bottom',) and t.fy < 2 else PLUM[2 + (t.fy == 2)], ['horn'])
    feather = '--a-- -bsa- -bsa- bbsa- -bsaa bbsa- -bsaa'.split(), 'bbsa- -bsaa bbsaa -bsa- -bsaa --sa- --s--'.split()
    for n, r in zip(('feelerb', 'feeler'), feather):
        f.over(card(r, {'a': GOLD[1], 'b': GOLD[2], 's': GOLD[0]}), [n])
    f.over(lambda t: GOLD[3 if t.fy % 2 == 0 else 1], ['link'])
    f.over(lambda t: GOLD[2], ['link_'])
    f.over(lambda t: GOLD[3 if t.face == 'top' else 0 if t.face == 'bottom' else 1], ['watch'])
    f.over(card('--GG-- -GggG- GwwwwG GkwwwG GwkkwG GwwwkG -gggg-'.replace('-GggG-', '-GGGG-').split(), {'G': GOLD[2], 'g': GOLD[1], 'w': WHITE, 'k': BLACK}), ['watch'])
    f.over(lambda t: 'clear' if t.fy == 0 and t.face in ('back',) and t.fx in (0, 1, 4, 5) or t.face in ('left', 'right') and t.fy == 0 or t.face == 'top' and t.fx in (0, 1, 4, 5) else None, ['watch'])
    # the lamp of her belly: half of every ring of it is fur and half is light
    for i in range(len(BELLY)):
        def ring(t, i=i):
            if t.face in ('front', 'back'):
                return PLUM[2]
            back = t.lz
            if back < 2:
                return FUR[(3 if t.face == 'top' else 2 if t.face != 'bottom' else 1) + (1 if back < 1 else 0)]
            return LAMP[(2 if t.face != 'bottom' else 1) + (1 if 0.25 < (t.fx + 0.5 if t.face in ('top', 'bottom') else t.fy + 0.5) / (t.fw if t.face in ('top', 'bottom') else t.fh) < 0.75 else 0)]
        f.over(shine(g, LAMP)(ring), ['belly%d' % i])
    f.over(sleeve('brush', list(reversed(FUR)), 0, 0, 4), ['brush'])
    f.over(lambda t: 'clear' if t.lz > 3 and (t.fx + t.fy) % 2 or t.lz > 2 and (t.fx + 2 * t.fy) % 4 == 1 and t.face in ('top', 'bottom') else FUR[3 if t.lz < 2 else 4 if t.face == 'top' else 2], ['brush'])
    f.over(lambda t: PLUM[4 if t.face == 'top' else 3 if t.fx < 3 else 2], ['thigh'])
    f.over(lambda t: PLUM[3 if t.face == 'top' else 2 if t.fx % 3 else 1], ['shin'])
    f.over(lambda t: PLUM[1], ['foot'])
    white = shine(g, (WHITE, GOLD[2], GOLD[3]))
    for w, W in WING.items():
        for k in range(len(W['cuts']) - 1):
            f.over(white(wing(w, W['cuts'][k])), ['%s%d' % (w, k)])
            f.over(lambda t: FUR[{'top': 4, 'bottom': 1}.get(t.face, 3) - (t.fx % 4 == 2)], ['%srib%d' % (w, k)])
    f.over(lambda t: 'clear' if t.fx in (0, 3) and t.fy % 3 == 1 else PLUM[2 if t.fx in (0, 3) else 3], ['train0'])
    f.over(lambda t: PLUM[2 if t.fx else 3], ['train1'])
    club = '-pppp- pggggp pgkkgp pgkkgp pggggp -pppp- --pp--'.split()
    f.over(shine(g, (GOLD[3],))(card(club, {'p': PLUM[2], 'g': GOLD[3], 'k': BLACK}, 'top')), ['train2'])
    for s, rows in IRIS.items():
        f.over(shine(g, (CYAN[2], CYAN[1]))(lambda t, s=s, rows=rows: {'c': CYAN[1], 'C': CYAN[2], 'k': BLACK}[rows[t.fy][t.fx]] if t.face in ('top', 'bottom') else CYAN[0] if s == 8 else BLACK), ['look%d' % s])

        def lid(t, s=s):
            # skin with a crease in it, and at its end the lashes
            if t.face in ('top', 'bottom'):
                back = min(s - 1, max(0, int(math.floor(t.lz * s / (s + 0.3)))))
                if s == 8 and back in (0, 7) and t.fx in (0, 7):
                    return 'clear'
                return PLUM[0] if back >= s - (2 if s == 8 else 1) and (t.fx % 2 or s == 4) or back == s - 1 else PLUM[5] if s > 4 and back == s // 2 - 1 else PLUM[4]
            return PLUM[2]
        f.over(lid, ['lid%d' % s])


def rig():
    """The same in numbers, for whoever has to know where an eye is without a picture of it."""
    p = os.path.join(JAVA, '..', '..', 'vigil', 'Rig.java'); s = open(p, encoding='utf-8').read()
    a, b = s.index('    // ---- made by '), s.index('    // ---- end of what is made')
    arr = lambda v: '{' + ', '.join('%s.0F' % (4 * q) for q in v) + '}'
    rows = ['{%d.0F, %d.0F, %d.0F, %d.0F, %d.0F}' % ('fore hind'.split().index(w), strip(w, x), 4 * (x - WING[w]['cuts'][strip(w, x)]), 4 * z, 2 * q) for w, x, z, q in EYES]
    new = '''    // ---- made by tools/deep_moth.py
    /** So many of the hundred each eye one sees stands for; how many one sees on one side, and on the fore wing of that. */
    public static final int EACH = %d, SEEN = %d, SEEN_FORE = %d;
    private static final float[][] CUTS = {%s};
    private static final float[][] ROOTS = {%s};
    /** Of the eyes one sees on one side: on which wing, on which strip of it, how far out on that and how far back, and half of how wide it is. */
    private static final float[][] EYES = {
        %s};
''' % (EACH, len(EYES), sum(e[0] == 'fore' for e in EYES), ', '.join(arr(W['cuts']) for W in WING.values()), ', '.join(arr(W['root']) for W in WING.values()), ',\n        '.join(', '.join(rows[i:i + 5]) for i in range(0, len(rows), 5)))
    if s[a:b] != new:
        open(p, 'w', encoding='utf-8').write(s[:a] + new + s[b:])


def every():
    m.write(); rig(); m.save('insomnia')


if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'look':
        awake = {('lid%d_%s' % (i, s)): {'scale': (1, 1, 0.02)} for i in range(len(EYES)) for s, _ in SIDES}
        ims = [m.look(None, ((-25, 14),), 7, ({**awake, **{'fore0_left': {'rot': (0, 0, -8)}, 'fore0_right': {'rot': (0, 0, 8)}}},)), m.look(None, ((0, 80), (-145, 20)), 6, (awake,)), m.look(None, ((-20, 6), (180, 80)), 6, ({},))]
        w = max(i.width for i in ims); o = Image.new('RGB', (w, sum(i.height for i in ims))); y = 0
        for i in ims:
            o.paste(i.convert('RGB'), (0, y)); y += i.height
        o.save(sys.argv[2]); print(o.size, m.w, m.h, sum(len(p['boxes']) for p in m.parts.values()), 'boxes')
    else:
        every()
