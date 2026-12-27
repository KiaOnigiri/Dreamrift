"""The solid parts of the two guards of the night: what of the moonflower stands still (its stalk, its leaves, the bulb, the young ones), and the tub it can grow in. Put together of boxes and painted by
deep_prop.py; the head of the flower and the whole of the spindle are drawn by the game itself (guard/night/client)."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from deep_prop import Prop as _Prop
from deep_props import _Late

CLEAR = (0, 0, 0, 0)


class Prop(_Prop):
    def model(self, mod='dreamrift', **extra):
        m = super().model(mod, **extra)
        tex = '%s:%s/%s' % (mod, self.kind, self.name)
        m['textures'] = {'p': tex, 'particle': tex}
        return m


STALK = _Late('0c2430', '153c42', '21584f', '33755f', '50946f', '7cb58a', 'b0d8ae', n=9, round=0.5, contrast=0.9, grain=(3.0, 0.06), rise=0.16, shade=0.34)
LEAF = _Late('0c2630', '143e44', '1f5a52', '2f7662', '4a9472', '76b68c', 'a8d8ae', n=9, round=0.2, contrast=0.55, grain=(2.4, 0.07), rise=0.10, shade=0.26)
SKIN = _Late('3a2038', '5c3450', '7e4e66', 'a06e7e', 'c2949a', 'e0beb8', n=9, round=0.7, contrast=0.9, grain=(1.4, 0.06), rise=0.10, shade=0.30)
STAVE = _Late('4a3d6a', '5f5085', '7768a0', '9082b8', 'a99dce', 'c4bae2', n=9, round=0.35, contrast=0.8, grain=(2.2, 0.07), rise=0.12, shade=0.30, rim=0.05)
HOOP = _Late('3e260e', '6b4617', '946a26', 'b98d3a', 'd8b25a', 'f0d48a', 'fdf0c4', n=9, round=0.45, contrast=0.95, grain=(3.0, 0.035), rise=0.10, shade=0.30, rim=0.07)
SOIL = _Late('2c2030', '3e2f3e', '524050', '68525e', '7e6670', n=8, round=0.1, contrast=0.6, grain=(1.6, 0.16), rise=0.0, shade=0.25)
PETALS = _Late('4a5ca4', '6c82c4', '96acde', 'c0d2f2', 'e4eefc', n=8, round=0.5, contrast=0.8, grain=(2.0, 0.05), rise=0.20, shade=0.20)
MOSS = _Late('16323a', '22504a', '35705a', '55926a', '86b684', n=8, round=0.2, contrast=0.6, grain=(1.4, 0.14), rise=0.06, shade=0.20)


def _hex(h, a=255):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def _heart(w, l, x, y):
    """Whether a spot of a leaf as wide and as long as this belongs to it: a heart, its point at the far end. x across, y from the stalk to the point, both at the middle of a texel."""
    s, d = y / l, abs(x - w / 2.0) / (w / 2.0)
    if s < 0.14:
        return 0.12 < d < 0.80                                                        # the two lobes, and the cleft where the stalk comes in
    k = 1.0 if s < 0.42 else math.cos((s - 0.42) / 0.60 * math.pi / 2) ** 0.75
    return d <= k + 0.02


def leaf(p, name, at, way, w, first, then, up, down, stuff=LEAF):
    """A leaf in two pieces: from the stalk it rises by one angle over so many texels, then hangs by another. way: n e s w."""
    x, y, z = at
    dx, dz = {'n': (0, -1), 's': (0, 1), 'e': (1, 0), 'w': (-1, 0)}[way]
    axis = 'x' if dx == 0 else 'z'
    # which way round lifts what points that way
    sign = {'n': 1, 's': -1, 'e': 1, 'w': -1}[way]
    half = w / 2.0

    def plane(tag, ox, oy, oz, l, angle, skip):
        lo, hi = [ox - half, oy, oz - half], [ox + half, oy, oz + half]
        if dx:
            lo[0], hi[0] = (ox, ox + l) if dx > 0 else (ox - l, ox)
        else:
            lo[2], hi[2] = (oz, oz + l) if dz > 0 else (oz - l, oz)
        p.box(name + tag, lo, hi, stuff, turn=(axis, sign * angle, (ox, oy, oz)) if angle else None, sides='u d')
        p.leaves[name + tag] = (way, w, first + then, skip, l)
    plane('.a', x, y, z, first, up, 0)
    a = math.radians(up)
    plane('.b', x + dx * first * math.cos(a), y + first * math.sin(a), z + dz * first * math.cos(a), then, down, first)
    return p


def _veins(p):
    """Cuts every leaf to its shape and draws its veins: a pale one down the middle, and side ones that leave it slantwise."""
    pale, dark = _hex('9cd0b4'), _hex('123a40')

    def f(t):
        if t.part not in p.leaves:
            return None
        way, w, l, skip, own = p.leaves[t.part]
        # how far from the stalk, and across: from the place on the side of the box
        along = t.fy if way in 'ns' else t.fx
        across = t.fx if way in 'ns' else t.fy
        rows = own
        north = {'u': {'n': rows - 1 - along, 's': along, 'e': along, 'w': rows - 1 - along}, 'd': {'n': rows - 1 - along, 's': along, 'e': along, 'w': rows - 1 - along}}[t.side][way]
        y = skip + north + 0.5
        x = across + 0.5
        if not _heart(w, l, x, y):
            return CLEAR
        d = abs(x - w / 2.0)
        if d < 0.6 and y < l * 0.86:
            return pale if t.side == 'u' else _hex('6fa892')
        if t.side == 'u' and int(y) % 3 == 1 and abs((y - d * 0.9) % 3.0 - 1.4) < 0.5 and d < w * 0.42:
            return _hex('63a98a')
        if not _heart(w, l, x + (1 if x > w / 2.0 else -1), y) and t.side == 'u':
            return _hex('2a6a5c')
        return None
    p.over(f)
    return p


def _new(name, **kw):
    p = Prop(name, **kw)
    p.leaves = {}
    return p


def _bulb(p, y):
    """The bulb looks out of the ground: papery skins, and a dry tuft."""
    p.box('bulb', (5.5, y - 0.5, 5.5), (10.5, y + 2, 10.5), SKIN).box('neck_skin', (6.5, y + 2, 6.5), (9.5, y + 3, 9.5), SKIN, sides='n s e w u')
    return p


def _sprout(tub):
    y = 7 if tub else 0
    p = _bulb(_new('moonflower_sprout' + ('_tub' if tub else '')), y)
    p.box('shoot', (7.5, y + 3, 7.5), (8.5, y + 6, 8.5), STALK)
    leaf(p, 'one', (8, y + 3, 7.5), 'n', 5, 2, 3, 45, 22.5); leaf(p, 'two', (8, y + 3.5, 8.5), 's', 5, 2, 2, 45, 45)
    return _veins(p)


def _young(tub):
    y = 7 if tub else 0
    p = _bulb(_new('moonflower_young' + ('_tub' if tub else '')), y)
    p.box('stem', (7, y + 3, 7), (9, y + 7.5, 9), STALK).box('stem_up', (7.5, y + 7.5, 7.5), (8.5, y + 13, 8.5), STALK)
    # its end is rolled in, as a fern's is
    p.box('curl_1', (7.5, y + 13, 5.5), (8.5, y + 14, 8.5), STALK).box('curl_2', (7.5, y + 11, 4.5), (8.5, y + 13.5, 5.5), STALK).box('curl_3', (7.5, y + 10.5, 5.5), (8.5, y + 11.5, 7), STALK).box('curl_4', (7.4, y + 11.5, 6.3), (8.6, y + 12.5, 7.3), PETALS)
    leaf(p, 'one', (8, y + 3.5, 7), 'n', 7, 3, 4, 22.5, -22.5); leaf(p, 'two', (9, y + 4.5, 8), 'e', 7, 3, 4, 45, 0)
    leaf(p, 'three', (8, y + 5.5, 9), 's', 5, 3, 3, 45, 0); leaf(p, 'four', (7, y + 6.5, 8), 'w', 5, 2, 3, 45, 22.5)
    return _veins(p)


def _stalk(tub, grown):
    """The lower half of one that is two blocks tall."""
    y = 7 if tub else 0
    p = _bulb(_new('moonflower_stalk' + ('' if grown else '_slim') + ('_tub' if tub else '')), y)
    k = lambda v: y + v * (16 - y) / 16.0
    p.box('stem_1', (7.5, y + 3, 7), (9.5, k(9), 9), STALK).box('stem_2', (6.5, k(9) - 1, 7.5), (8.5, k(13), 9.5), STALK).box('stem_3', (7, k(13) - 1, 7), (9, 16, 9), STALK, sides='n s w e')
    if grown:
        leaf(p, 'one', (8, k(3.5), 7.5), 'n', 9, 3, 6, 22.5, -22.5); leaf(p, 'two', (9, k(5.5), 8), 'e', 9, 3, 6, 22.5, -22.5)
        leaf(p, 'three', (8, k(7.5), 9), 's', 7, 3, 5, 45, 0); leaf(p, 'four', (7, k(10), 8), 'w', 7, 3, 5, 45, 0)
        leaf(p, 'five', (8, k(12.5), 7.5), 'n', 5, 2, 4, 45, 22.5)
    else:
        leaf(p, 'one', (8, k(3.5), 7.5), 'n', 7, 3, 5, 22.5, -22.5); leaf(p, 'two', (9, k(6), 8), 'e', 7, 3, 4, 45, 0)
        leaf(p, 'three', (8, k(8.5), 9), 's', 7, 3, 4, 45, 0); leaf(p, 'four', (7, k(11), 8), 'w', 5, 2, 4, 45, 22.5)
    return _veins(p)


def _tendril(p, y, side):
    """A thread it holds on by, and holds on to nothing."""
    s = 1 if side == 'e' else -1
    a = lambda x0, x1: (min(8 + s * x0, 8 + s * x1), max(8 + s * x0, 8 + s * x1))
    for n, (x0, x1), (y0, y1) in (('t1', (1, 4), (y, y + 1)), ('t2', (3, 4), (y + 1, y + 3)), ('t3', (4, 6), (y + 2, y + 3)), ('t4', (5, 6), (y, y + 2))):
        lo, hi = a(x0, x1)
        p.box(n, (lo, y0, 8), (hi, y1, 8), STALK, sides='n s')
    return p


def _neck():
    """The upper half of a grown one, as far as it stands still: over this the game bends it itself."""
    p = _new('moonflower_neck')
    p.box('stem', (7, 0, 7), (9, 4, 9), STALK, sides='n s w e')
    leaf(p, 'one', (8, 1, 9), 's', 5, 2, 4, 45, 0); leaf(p, 'two', (8, 2.2, 7), 'n', 5, 2, 3, 45, 22.5)
    return _veins(_tendril(p, 0, 'e'))


def _green():
    """The upper half of one that has not flowered yet: a green bud, tight as a fist."""
    p = _new('moonflower_green')
    p.box('stem', (7, 0, 7), (9, 6, 9), STALK, sides='n s w e').box('cup', (6.5, 5.5, 6.5), (9.5, 7.5, 9.5), STALK)
    p.box('bud', (6, 7.5, 6), (10, 11.5, 10), LEAF).box('bud_up', (6.5, 11.5, 6.5), (9.5, 13.5, 9.5), LEAF).box('tip', (7, 13.5, 7), (9, 14.5, 9), PETALS).box('tip_up', (7.5, 14.5, 7.5), (8.5, 15.5, 8.5), PETALS)
    leaf(p, 'one', (8, 1, 9), 's', 5, 2, 3, 45, 0); leaf(p, 'two', (8, 2.5, 7), 'n', 5, 2, 3, 45, 22.5)

    def seams(t):
        if t.part in ('bud', 'bud_up') and t.side in 'nsew' and (t.fx + (0 if t.part == 'bud' else 1)) % 2 == 0 and t.fy % 4 != 3:
            return _hex('3f8a6e')
        return None
    p.over(seams)
    return _veins(p)


def _tub():
    """A tub of dreamwood staves with two brass hoops, dark soil in it and a little moss."""
    p = _new('moon_tub')
    p.box('foot', (3, 0, 3), (13, 2, 13), STAVE).box('body', (2, 2, 2), (14, 8, 14), STAVE, sides='n s w e d')
    p.box('hoop_low', (2.6, 0.6, 2.6), (13.4, 1.6, 13.4), HOOP, sides='n s w e u d').box('hoop', (1.6, 4.5, 1.6), (14.4, 5.7, 14.4), HOOP)
    # its rim, and the soil a little lower
    p.box('rim_n', (2, 8, 2), (14, 9, 3.5), STAVE).box('rim_s', (2, 8, 12.5), (14, 9, 14), STAVE).box('rim_w', (2, 8, 3.5), (3.5, 9, 12.5), STAVE).box('rim_e', (12.5, 8, 3.5), (14, 9, 12.5), STAVE)
    p.box('soil', (3, 6, 3), (13, 7, 13), SOIL, sides='u')
    p.box('ear_w', (0.5, 6.5, 6.5), (2, 9.5, 9.5), STAVE).box('ear_e', (14, 6.5, 6.5), (15.5, 9.5, 9.5), STAVE)

    def staves(t):
        if t.part in ('body', 'foot') and t.side in 'nsew' and t.fx % 3 == (2 if t.part == 'body' else 1):
            return _hex('66578c') if t.fy < 3 else _hex('57497c')
        if t.part == 'hoop' and t.side in 'nsew' and t.fx in (2, 10):
            return _hex('fdf0c4')
        if t.part == 'soil' and (t.fx * 5 + t.fy * 3) % 11 in (0, 4) and (t.fx in (0, 1, 8, 9) or t.fy in (0, 1, 8, 9)):
            return _hex('35705a') if (t.fx + t.fy) % 2 else _hex('55926a')
        if t.part in ('ear_w', 'ear_e') and t.fx in (1,) and t.fy == 1 and t.side in 'ew':
            return _hex('2e2440')
        return None
    p.over(staves)
    return p


PROPS = {'moonflower_sprout': lambda: _sprout(False), 'moonflower_sprout_tub': lambda: _sprout(True), 'moonflower_young': lambda: _young(False), 'moonflower_young_tub': lambda: _young(True),
         'moonflower_stalk': lambda: _stalk(False, True), 'moonflower_stalk_tub': lambda: _stalk(True, True), 'moonflower_stalk_slim': lambda: _stalk(False, False), 'moonflower_stalk_slim_tub': lambda: _stalk(True, False),
         'moonflower_neck': _neck, 'moonflower_green': _green, 'moon_tub': _tub}

if __name__ == '__main__':
    from px import save
    for _n in sys.argv[1:] or PROPS:
        _p = PROPS[_n]()
        save(_p.paint(), 'block/%s.png' % _n)
        print('painted', _n, _p.size, len(_p.boxes))
