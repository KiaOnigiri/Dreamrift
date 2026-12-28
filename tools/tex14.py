"""What one wears of the mod, each thing in a form of its own (client/model/Worn.java): the cloak of midnight, the mantle of the weaver, the mask of the sleepwalker,
boots of cloud. Painted as bodies in space, see form.py."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from form import Form, Stuff, noise3
from skin import _hash
from tone import tones, blend
from px import rgb

MODEL = 'client/model/Worn.java'
GOLD = tones('6a3c12', 'a8691e', 'dd9f35', 'f8cd5e', 'fff1b6', n=9)
BONE = tones('4e4238', '7d6f5a', 'b0a184', 'd8ccae', 'f2ead4', 'fffaf0', n=10)


def folds(step, deep, slant=0.0):
    """Cloth that hangs: broad folds, light on their backs."""
    def g(t, seed):
        import numpy as np
        a = t.p[:, 0] + t.p[:, 2] * 0.6 + t.p[:, 1] * slant
        return np.sin(a * 2 * math.pi / step + seed) * deep + (noise3(t.p, 3.2, seed) - 0.5) * 0.05
    return g


def cloak():
    """The night of the Terror's own shroud, bordered with its gold; on the back the crescent with its star, about it small stars; the hem torn and paling as if day came."""
    f = Form.read(MODEL, 'Cloak')
    night = ('07061a', '100d2c', '1c1644', '2c225f', '41327e', '5b48a0', '7a66bf')
    cloth = Stuff(night, n=13, round=0.35, contrast=0.95, grain=folds(4.6, 0.055), rise=0.16, shade=0.30, lift=-0.02, seed=3)
    f.lay(['body', 'right_arm', 'left_arm', 'cape', 'hem', 'hood'], cloth)
    f.lay(r'body\.3', Stuff(('6a3c12', 'a8691e', 'dd9f35', 'f8cd5e', 'fff1b6'), n=9, round=0.6, grain=None, rise=0, shade=0.1, lift=0.12))
    f.paint()
    ramp = cloth.ramp
    f.over(lambda t: 0.02 + (t.ly / 15.0) * 0.06 if t.face == 'back' else -0.10 if t.face == 'front' else None, ['cape'])                 # it pales downwards; its inner side is dark
    f.over(lambda t: 0.09 + t.ly * 0.012 if t.face == 'back' else -0.08 if t.face == 'front' else None, ['hem'])
    # gold along both sides of the cape, along the lapels and round the short sleeves
    f.over(lambda t: GOLD[5 if t.fy % 5 else 6] if t.face == 'back' and t.fx in (0, 10) else GOLD[4] if t.face in ('left', 'right') else None, ['cape'])
    f.over(lambda t: GOLD[4 if t.fy < 2 else 3] if t.face == 'back' and t.fx in (0, 10) and t.fy < 4 else None, ['hem'])
    f.over(lambda t: GOLD[5 if t.fy % 4 else 6] if t.face == 'front' and t.fx == 2 else None, [r'body.1'])
    f.over(lambda t: GOLD[4 if t.fy % 4 else 5] if t.face == 'front' and t.fx == 0 else None, [r'body.2'])
    f.over(lambda t: GOLD[5 if t.face in ('front', 'right') else 4] if t.face not in ('top', 'bottom') and t.fy == t.fh - 1 else 'clear' if t.face == 'bottom' else None, ['right_arm'])
    f.over(lambda t: 'clear' if t.face == 'bottom' else None, ['body'])
    # the clasp: a red stone in gold
    f.stamp(r'body.3', 'front', 0, 0, 'grg\ngRg', {'g': GOLD[6], 'r': rgb('f2705a'), 'R': rgb('a3202c')})
    # the crescent and its star, as on the shroud it was cut from
    f.stamp('cape', 'back', 2, 5, """
..gg...
.g.....
gg...s.
gg..sSs
gg...s.
.g.....
..gGg..
""", {'g': GOLD[5], 'G': GOLD[6], 's': GOLD[6], 'S': GOLD[8]})
    for part, face, x, y, k in (('cape', 'back', 8, 4, 0), ('cape', 'back', 3, 13, 1), ('cape', 'back', 7, 12, 0), ('cape', 'back', 1, 5, 1), ('cape', 'back', 9, 14, 1), ('hem', 'back', 4, 1, 0), ('hem', 'back', 8, 2, 1),
                                ('right_arm', 'right', 1, 2, 0), ('right_arm', 'right', 4, 4, 1), ('right_arm', 'front', 2, 3, 1), ('right_arm', 'back', 2, 2, 1), ('body', 'front', 1, 3, 1), ('body', 'front', 8, 2, 0),
                                ('body.1', 'front', 0, 4, 1), ('body.2', 'front', 2, 2, 0), ('hood', 'back', 2, 1, 1), ('hood', 'back', 5, 2, 0)):
        f.put(part, face, x, y, rgb('e9dcff') if k == 0 else rgb('9d86d8'))
    # the hood thrown back: dark in its fold
    f.over(lambda t: -0.14 if t.face == 'top' and 0 < t.fx < t.fw - 1 and t.fy > 0 else None, ['hood'])
    # the hem is torn: tongues of unlike length, each with a paler edge
    low = [5, 4, 5, 3, 4, 5, 5, 3, 5, 4, 5]
    def torn(t):
        if t.face in ('bottom', 'left', 'right'):
            return 'clear' if t.face == 'bottom' or t.fy > low[0 if t.face == 'right' else 10] else None
        x = t.fx if t.face == 'back' else 10 - t.fx
        return 'clear' if t.fy > low[x] else (ramp[11] if t.face == 'back' else ramp[7]) if t.fy == low[x] else None
    f.over(torn, ['hem'])
    f.save('entity/worn_cloak.png')


def mantle():
    """Woven of the threads of dreams, aslant, light over dark; a border at each edge, a fringe; the fang of the Eater for a clasp; needles on its threads."""
    f = Form.read(MODEL, 'Mantle')
    weave = lambda t, seed: (((t.u + t.v) % 4 < 2) - 0.5) * 0.075 + (((t.u - t.v) % 6 == 0) * 0.05) + (noise3(t.p, 3.5, seed) - 0.5) * 0.06
    lilac = ('1c1140', '301f62', '493384', '6549a6', '856ac6', 'ab92e2', 'd6c6f6')
    cloth = Stuff(lilac, n=13, round=0.35, contrast=0.85, grain=weave, rise=0.12, shade=0.30, lift=-0.04, seed=5)
    f.lay(['body', 'right_arm', 'left_arm', 'front', 'back'], cloth)
    f.lay(r'body$', cloth.but(ramp=('3a2a5e', '5a4590', '8468bc', 'ae95dc', 'd6c6f4', 'f4ecff'), n=11, round=0.75, lift=0.06))
    f.lay('thread', Stuff(('6a55a4', '9c86d0', 'cdbcf0', 'f2eaff'), n=6, round=0.6, grain=None, rise=0.0, shade=0.1, lift=0.05))
    f.lay('fang', Stuff(('7d6f5a', 'b0a184', 'd8ccae', 'f2ead4', 'fffaf0'), n=8, round=0.6, grain=None, rise=0.25, shade=0.05, lift=0.02))
    f.lay(r'body\.2', Stuff(('6a3c12', 'a8691e', 'dd9f35', 'f8cd5e', 'fff1b6'), n=9, round=0.6, grain=None, rise=0, shade=0.1, lift=0.12))
    f.paint()
    r = cloth.ramp
    f.stamp(r'body.2', 'front', 0, 0, 'gG\nhg', {'G': GOLD[7], 'g': GOLD[5], 'h': GOLD[4]})
    f.over(lambda t: 'clear' if t.face == 'bottom' else None, ['body.1', 'right_arm'])
    def edge(n):
        def g(t):
            if t.face in ('top', 'bottom'):
                return 'clear' if t.face == 'bottom' else None
            last = t.fh - 1
            if t.fy == last:                                                                                     # the fringe
                return 'clear' if (t.fx + n) % 2 else r[9 if t.fx % 4 else 11]
            if t.fy == last - 1:
                return r[3]
            if t.fy == last - 2:                                                                                 # the border: a gold thread through dark
                return GOLD[5] if (t.fx + n) % 3 == 0 else r[4]
            return None
        return g
    f.over(edge(0), ['back', 'front']); f.over(edge(1), ['right_arm'])
    # on the back what a weaver weaves: a wheel of eight threads
    f.stamp('back', 'back', 2, 1, """
w..w..w
.w.w.w.
..www..
wwwGwww
..www..
.w.w.w.
w..w..w
""", {'w': r[11], 'G': GOLD[7]})
    f.over(lambda t: (GOLD[7 if t.fy == t.fh - 2 else 5] if t.fy >= t.fh - 2 else None) if t.face not in ('top', 'bottom') else GOLD[4] if t.face == 'bottom' else None, f.names('thread'))
    f.save('entity/worn_mantle.png')


def mask():
    """A face of old plaster, asleep: shut lids, a mouth hardly there, a crack from the brow; a cord of plaited hair behind."""
    f = Form.read(MODEL, 'Mask')
    plaster = Stuff(('4e4238', '7d6f5a', 'b0a184', 'd8ccae', 'f2ead4', 'fffaf0'), n=10, round=0.40, contrast=0.8, grain=(3.0, 0.035), rise=0.20, shade=0.12, lift=0.12, seed=7)
    f.lay('head', plaster)
    f.lay([r'head\.[4-9]'], Stuff(('3a2412', '5e3c20', '85592f', 'ad7c48', 'd0a470'), n=8, round=0.3, grain=None, rise=0, shade=0.1, lift=0.0))
    f.paint()
    k, m, d = rgb('2c1d3e'), rgb('6d5a66'), BONE[4]
    f.stamp('head', 'front', 0, 0, """
.........
......c..
.....c...
......c..
.........
.........
.........
...mkm...
.........
""", {'c': rgb('4a3a44'), 'd': d, 'm': m, 'k': k})
    # the lids: two arcs that hang, and the shadow of the lashes under them
    for x, y in ((0 + 1, 4), (2, 5), (3, 4), (5, 4), (6, 5), (7, 4)):
        f.put('head', 'front', x, y, k)
    for x, y in ((1, 5), (3, 5), (5, 5), (7, 5), (2, 6), (6, 6)):
        f.put('head', 'front', x, y, BONE[5])
    for x, y in ((1, 7), (7, 7)):                                                                                  # a blush of violet, hardly seen
        f.put('head', 'front', x, y, rgb('cdb6bf'))
    for x, y in ((0, 0), (8, 0), (0, 8), (8, 8), (1, 8), (7, 8)):
        f.put('head', 'front', x, y, (0, 0, 0, 0)); f.put('head', 'back', 8 - x, y, (0, 0, 0, 0))
    f.over(lambda t: -0.16 if t.face == 'back' else 'clear' if t.face in ('top', 'bottom') and t.fx in (0, 8) or t.face == 'bottom' and t.fx in (1, 7) or t.face in ('left', 'right') and t.fy in (0, 8) else None, ['head'])
    cord = [rgb('5e3c20'), rgb('85592f'), rgb('ad7c48'), rgb('6e4826')]
    f.over(lambda t: 'clear' if t.face in ('top', 'bottom', 'front') else cord[(t.fx + (2 if t.face == 'back' else 0)) % 4], ['head.4'])
    # (each of the two ends that hang is two boxes, one to a side: 6 and 7, 8 and 9)
    f.over(lambda t: cord[(t.fy + t.fx) % 3], ['head.6', 'head.8'])
    f.save('entity/worn_mask.png')


def boots():
    """Cloud pressed into boots: white over blue shadow, a seam of gold over the foot, the sole as the under side of a cloud is."""
    f = Form.read(MODEL, 'Boots')
    puff = Stuff(('6f7fb4', '92a1cf', 'b4c1e4', 'd2dcf3', 'eaf0fb', 'ffffff'), n=11, round=0.62, contrast=1.0, grain=(2.4, 0.07), rise=0.22, shade=0.26, lift=0.10, seed=9)
    f.lay('right_leg', puff); f.lay('left_leg', puff)
    f.lay([r'right_leg\.3', r'left_leg\.3'], puff.but(lift=-0.10, rise=0.0)); f.lay([r'right_leg\.1', r'left_leg\.1', r'right_leg\.[45]', r'left_leg\.[45]'], puff.but(lift=0.18, grain=(1.8, 0.10)))
    f.paint()
    for x, y, v in ((1, 1, 6), (2, 1, 7), (3, 1, 5), (2, 0, 5)):
        f.put('right_leg.2', 'front', x, y, GOLD[v])
    f.put('right_leg', 'front', 2, 1, GOLD[6]); f.put('right_leg', 'front', 2, 3, GOLD[5])
    f.save('entity/worn_boots.png')


def amulet():
    """A violet cord round the neck that comes down to an eye of green stone in gold."""
    f = Form.read(MODEL, 'Amulet')
    f.lay('eye', Stuff(('6a3c12', 'a8691e', 'dd9f35', 'f8cd5e', 'fff1b6'), n=9, round=0.6, grain=None, rise=0, shade=0, lift=0.10))
    f.paint()
    v = tones('4b2f8e', '7a55c8', 'a985ea', 'd6bdf8', n=6)
    for face in ('front', 'back'):
        f.stamp('body', face, 0, 0, 'a.....b\nb.....a\n.b...a.\n..b.a..', {'a': v[4], 'b': v[3]})
    # (what has no thickness is two boxes, one to a side: the front of the cord is 0 and 1, and what goes round the neck 2 and 3)
    for z in range(5):
        for x in (0, 6):
            f.put('body.2', 'top', x, z, v[4 - z % 2]); f.put('body.2', 'bottom', x, z, v[2])
    for x in range(1, 6):
        f.put('body.2', 'top', x, 0, v[3]); f.put('body.2', 'bottom', x, 0, v[2])
    f.stamp('eye', 'front', 0, 0, 'gEg\nheh', {'g': GOLD[6], 'h': GOLD[4], 'E': rgb('6ff0d2'), 'e': rgb('1f9a86')})
    f.save('entity/worn_amulet.png')


if __name__ == '__main__':
    for n in sys.argv[1:] or ('cloak', 'mantle', 'mask', 'boots', 'amulet'):
        globals()[n]()
    print('worn things painted')
