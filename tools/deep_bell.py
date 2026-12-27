"""The diving bell, painted as the game paints its own things: four to six flat tones to a stuff, a clump of the next here and there, rivets of one texel, copper that has gone green under its ledges, and before the
windows bars like those of iron. Its boxes stand in BellModel.java.
    python3 tools/deep_bell.py"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from form import Form
from skin import Skin
from px import rgb
from deep_plain import T, mottled, shine
from deep_plain import _hash

COPPER = T('54281a', '7a3c26', '9e5535', 'bb714a', 'd49468')
GREEN = T('3c7464', '5a9880')
BRASS = T('57390f', '7d5a20', 'a47d2d', 'c69f45', 'e4c878')
IRON = T('1f2833', '303c49', '455360', '5e6e7b', '7e8e99')
WOOD = T('341b12', '4e2b1a', '6c4026', '8a5a38')
VELVET = T('5a1a34', '80294a', 'a54260', 'c46680')
SKY = T('0e1640', '172658', '22366e')
LEAF = T('e0b45c', 'ffe9a8')
LAMP = T('e8a040', 'ffd470', 'fff0b8', 'ffffff')
PAPER = T('c4b48e', 'e6dabc')
RED = T('6a1a1c', 'a02c28', 'd0503c')
DARK = rgb('0c1018')

STUFFS = ((IRON, 2, 'rim skirt weight rib ribbed ring finger shoe gun gun.3 sonar sonar.1 gland stern shoulder claw tong axle cheek cheek.1 axle.1 shoulder.1 stern.1 left_lever right_lever'),
          (COPPER, 2, 'wall dome domed crown'),
          (BRASS, 2, 'sill head cornice post band strap collar dial blade pipe gun.1 gun.2 gun.4 dish dish.1 dish.2 wheel bracket fork fork.1 fork.2 lamp lamp.1 lamp.2 hub hub.1 pin valve valve.1'),
          (WOOD, 2, 'seat locker shelf board board.1'), (VELVET, 2, 'cushion'), (IRON, 1, 'floor'))


def paint():
    f = Form.read('deep/client/model/BellModel.java')
    glow = Skin(f.w, f.h); glow.boxes = f.boxes
    # each kind once: the eight sides have one skin
    first, kind = {}, {}
    for n in f.geo:
        k = n.split('_', 1)[1] if n.startswith('limb') and '_' in n else n
        kind[n] = k
        b = f.geo[n]
        first.setdefault((b.u, b.v), n)
    named = lambda *what: [n for n in first.values() if kind[n] in what or kind[n].split('.')[0] in what]
    for tones, base, names in STUFFS:
        names = names.split()
        for n in first.values():
            if kind[n] in names or kind[n].split('.')[0] in names and not any(kind[n] in q.split() for _t, _b, q in STUFFS):
                f.over(mottled(kind[n], tones, base, 0.07 if tones is IRON else 0.11, 2), [n])

    def edge(tones, up=4, low=0, sides=('front', 'back', 'left', 'right')):
        return lambda t: None if t.face not in sides else tones[up] if t.fy == 0 and t.fh > 2 else tones[low] if t.fy == t.fh - 1 and t.fh > 2 else None
    f.over(edge(BRASS), named('sill', 'head', 'cornice', 'band', 'collar')); f.over(edge(COPPER), named('wall', 'dome', 'domed', 'crown')); f.over(edge(IRON, 3), named('skirt', 'rim', 'ribbed'))

    # copper goes green where the water stands: under the ledges, in clumps
    def patina(t):
        if t.face in ('back', 'bottom'):
            return None
        c = (t.fx + (t.fy // 2) % 2) // 2
        if t.face == 'top':
            return GREEN[_hash(c, t.fy // 2, 9) > 0.6] if _hash(c, t.fy // 2, 5) > 0.90 else None
        q = _hash(c, 1, 7)
        return GREEN[t.fy > 1] if q > 0.76 and 0 < t.fy <= (3 if q > 0.88 else 2) else None
    f.over(patina, named('wall', 'dome', 'domed', 'crown'))

    # rivets: one lighter texel, and a dark one under it
    def rivets(tones, every, first_, rows):
        def h(t):
            if t.face not in ('front', 'back') or t.fx % every != first_:
                return None
            return tones[4] if t.fy in rows else tones[0] if t.fy - 1 in rows else None
        return h
    f.over(rivets(IRON, 4, 2, (1,)), named('skirt')); f.over(rivets(COPPER, 5, 2, (2, 6)), named('wall')); f.over(rivets(BRASS, 5, 2, (2,)), named('head')); f.over(rivets(BRASS, 4, 2, (1,)), named('band'))
    f.over(lambda t: (IRON[4] if t.fy % 6 == 3 else IRON[1] if t.fy % 6 == 4 else None) if t.face == 'front' and t.fx == 1 + (t.fy // 6) % 2 else None, named('rib'))
    f.over(lambda t: BRASS[3 if t.fx == 0 else 1 if t.fx == t.fw - 1 else 2] if t.face in ('front', 'back') and t.fh > 20 else None, named('post'))
    f.over(lambda t: BRASS[4] if t.face == 'front' and t.fx in (0, t.fw - 1) and t.fy in (0, t.fh - 2) else None, ['limb0_post.1', 'limb0_post.2'])

    # bars before a window
    def bars(t):
        if t.face != 'front':
            return 'clear'
        up = t.fx in (0, 1, 7, 8, 13, 14, 20, 21)
        if t.fy in (17, 18):
            return IRON[3 if t.fy == 17 else 1]
        return IRON[(3 if t.fx in (0, 7, 13, 20) else 1) - (1 if t.fy % 9 == 4 and t.fx in (0, 7, 13, 20) else 0)] if up else 'clear'
    f.over(bars, named('guard'))

    # within: boards about the walls, and a ceiling painted as a night with stars of gold leaf
    f.over(lambda t: None if t.face != 'back' else WOOD[3] if t.fy == 0 else WOOD[0] if t.fy == t.fh - 1 or t.fx % 5 == 4 else WOOD[1 + (_hash(t.fx // 5, t.fy // 3, 4) > 0.5)], named('wall'))
    f.over(lambda t: SKY[1 if _hash(t.fx // 3, t.fy // 3, 8) > 0.3 else 0] if t.face == 'bottom' or t.face == 'back' else None, named('dome', 'domed', 'crown'))
    for part, spots in (('limb0_dome', ((3, 5, 1), (10, 6, 0), (16, 3, 1))), ('limb0_domed', ((3, 3, 0), (9, 5, 1))), ('limb0_crown', ((4, 4, 1),))):
        fx, fy, fw, fh = f.faces(part)['bottom']
        for x, y, big in spots:
            f.px[fx + x, fy + y] = LEAF[1]
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if big else ():
                f.px[fx + x + dx, fy + y + dy] = LEAF[0]

    # the floor: bars laid across, dark between them
    f.over(lambda t: (IRON[3] if t.fx in (0, t.fw - 1) or t.fy % 5 == 0 else IRON[2] if t.fx % 4 == 0 else DARK) if t.face == 'top' else IRON[0] if t.face == 'bottom' else None, named('floor'))
    # the pipe: seams and rings
    f.over(lambda t: (BRASS[4] if t.fy % 12 == 0 else BRASS[1] if t.fy % 12 == 1 or t.fx == t.fw - 1 else None) if t.face not in ('top', 'bottom') else None, named('pipe'))
    # seats: a frame, cushions with buttons and a braid
    f.over(lambda t: WOOD[1] if t.face in ('front', 'back') and (t.fx in (1, t.fw - 2) and 0 < t.fy < t.fh - 1 or t.fy in (1, t.fh - 2) and 0 < t.fx < t.fw - 1) else WOOD[3] if t.face == 'top' and t.fy == 0 else None, ['limb0_seat.1'] + named('locker', 'board'))
    f.over(lambda t: VELVET[3 if t.fx % 2 else 1] if t.face not in ('top', 'bottom') else VELVET[0] if t.fx % 5 == 2 and t.fy % 4 == 2 else None, named('cushion'))
    k = named('locker')[0]; fx, fy, fw, fh = f.faces(k)['back']
    for x, y, c in ((6, 3, 4), (7, 3, 3), (6, 4, 2), (7, 4, 1)):
        f.px[fx + x, fy + y] = BRASS[c]
    f.over(lambda t: WOOD[3] if t.face in ('front', 'back', 'top') and t.fx % 9 == 4 else None, named('shelf'))

    # the dials: what is outside, and what is left
    k = named('dial')[0]
    DIAL = '-bbbbbbbb- bbppppppbb bppkppkppb bpppppprpb bkpppprppk bppppkpppb bppppppppb bpkppppkpb bbppppppbb -bbbbbbbb-'.split()
    ink = {'b': BRASS[3], 'p': PAPER[1], 'k': DARK, 'r': RED[2], '-': BRASS[0]}
    f.over(lambda t: ink[DIAL[t.fy][t.fx]] if t.face == 'back' else None, [k])
    fx, fy, fw, fh = f.faces(k)['back']
    for y in range(10):
        for x in range(10):
            if DIAL[y][x] in 'pkr':
                glow.px[fx + x, fy + y] = tuple(int(q * 0.34) for q in f.px[fx + x, fy + y][:3]) + (255,)

    # the board of the one who takes it down: two slots for the levers, and four knobs
    fx, fy, fw, fh = f.faces('board.1')['top']
    for x in (1, 2, 13, 14):
        for y in range(1, 5):
            f.px[fx + x, fy + y] = DARK
    for x, y, c in ((7, 1, BRASS[4]), (8, 1, BRASS[2]), (7, 4, rgb('3a6a8a')), (8, 4, RED[2])):
        f.px[fx + x, fy + y] = c
    f.over(lambda t: RED[2 if t.face == 'top' or t.fy == 0 else 1], ['left_lever.1', 'right_lever.1']); f.over(lambda t: IRON[4 if t.fx == 0 else 3], ['left_lever', 'right_lever'])

    # the wheels over it: grooved where the links run
    f.over(lambda t: (BRASS[0] if t.fx in (2, 3) else None) if t.face not in ('left', 'right') else BRASS[4] if t.fx in (2, 3) and t.fy in (2, 3) else BRASS[1] if t.fx in (0, 5) and t.fy in (0, 5) else None, named('wheel'))

    # the lantern: a rim, a cross of wire over the glass, light
    def lens(t):
        if t.face != 'front':
            return 'clear'
        r = max(abs(t.fx - 4.5), abs(t.fy - 4.5)) + min(abs(t.fx - 4.5), abs(t.fy - 4.5)) * 0.5
        c = BRASS[1] if (t.fx in (4, 5) or t.fy in (4, 5)) and r > 3 else LAMP[3 if r < 1.6 else 2 if r < 3 else 1 if r < 5 else 0]
        glow.px[t.u, t.v] = c
        return c
    f.over(lens, ['lens'])
    f.over(lambda t: BRASS[4 if t.fy == 0 or t.fx == 0 else 1] if t.face in ('front', 'back') and (t.fx in (0, t.fw - 1) or t.fy in (0, t.fh - 1)) else None, ['lamp.1'])
    f.over(lambda t: BRASS[0] if t.face in ('left', 'right', 'top') and t.fx % 3 == 1 and 2 < t.fy < 8 else None, ['lamp'])

    def bulb(t):
        c = LAMP[1 if t.face in ('top', 'bottom') else 3 if t.fy < 2 else 2]
        glow.px[t.u, t.v] = c
        return c
    f.over(bulb, named('bulb'))
    # blades: bronze, worn bright at the edge
    f.over(lambda t: BRASS[4] if t.face in ('front', 'back') and t.fx == 0 else None, named('blade'))
    f.over(lambda t: IRON[4 if t.fy == 0 else 1] if t.face in ('front', 'back') and t.fy in (0, t.fh - 1) else None, named('ring'))
    f.over(lambda t: IRON[4] if t.fy in (0, t.fh - 1) else None, ['tong'])

    # the glass: nearly nothing; a rim, and one slanting gleam
    def glass(t):
        if t.face != 'front':
            return 'clear'
        k = (t.fx + t.fy) % 30
        if 0 < t.fx < t.fw - 1 and 0 < t.fy < t.fh - 1:
            return rgb('e8fbff')[:3] + (70,) if k in (6, 7, 8, 11) else rgb('8cc8d4')[:3] + (22,)
        return rgb('a8d8e0')[:3] + (90,)
    f.over(glass, named('glass'))
    f.save('entity/deep/bell.png'); glow.save('entity/deep/bell_glow.png')


if __name__ == '__main__':
    paint()
