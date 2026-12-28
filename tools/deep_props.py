"""The small solid things of the deep, each a function that gives a Prop (see deep_prop.py). deep_data.py writes their models, deep_tex.py paints them."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from deep_prop import Prop

PROPS = {}


def prop(f):
    PROPS[f.__name__] = f
    return f


class _Late:
    """What a thing is made of is only worked out when it is painted: the data needs the boxes alone."""
    def __init__(self, *ramp, **kw):
        self._hex, self._kw, self._s = ramp, kw, None

    def __getattr__(self, k):
        if k.startswith('__'):
            raise AttributeError(k)
        if self._s is None:
            from form import Stuff
            self._s = Stuff(self._hex, **self._kw)
        return getattr(self._s, k)

    def but(self, **kw):
        ramp = kw.pop('ramp', self._hex)
        return _Late(*ramp, **dict(self._kw, **kw))


BRASS = _Late('3e260e', '6b4617', '946a26', 'b98d3a', 'd8b25a', 'f0d48a', 'fdf0c4', n=9, round=0.45, contrast=0.95, grain=(3.0, 0.035), rise=0.10, shade=0.30, rim=0.07)
COPPER = _Late('4a1c12', '74301d', '9c492c', 'bf6841', 'dc8f62', 'f2bd94', n=9, round=0.45, contrast=0.95, grain=(3.0, 0.04), rise=0.10, shade=0.30, rim=0.06)
IRON = _Late('171c28', '262e3d', '3a4556', '536071', '71808f', '97a5b1', 'c4ced4', n=9, round=0.45, contrast=0.95, grain=(3.0, 0.04), rise=0.08, shade=0.30, rim=0.05)
DARK = _Late('0c1220', '141c2e', '1f2a40', '2e3b54', '42516b', '5c6d86', n=8, round=0.4, grain=(3.0, 0.04), rise=0.05, shade=0.25)
WOOD = _Late('2a180c', '442a15', '5f3e20', '7b5630', '987244', 'b8925e', n=9, round=0.3, contrast=0.8, grain=(2.2, 0.08), rise=0.10, shade=0.30, rim=0.05)
OLD_WOOD = _Late('241d1b', '3a302b', '53473e', '6e6052', '8a7c69', 'a99b84', n=9, round=0.3, contrast=0.8, grain=(2.2, 0.09), rise=0.12, shade=0.30, rim=0.05)
SHELL = _Late('5a4a66', '7f6a82', 'a58c9a', 'c7b0b0', 'e2cfc8', 'f4e8dc', 'fffaf0', n=10, round=0.6, contrast=0.85, grain=(2.0, 0.05), rise=0.12, shade=0.30)
FLESH = _Late('6a2a4a', '93405e', 'b96178', 'd98a94', 'f0b6b2', 'fbdcd2', n=8, round=0.6, grain=(2.0, 0.05), rise=0.05, shade=0.25)
PEARL = _Late('8a86b4', 'b6b0d2', 'd8d2e8', 'f0ecf8', 'ffffff', n=7, round=1.0, contrast=1.3, grain=None, rise=0.0, shade=0.0)
LIGHT = _Late('e08a2c', 'fbb648', 'ffdb7e', 'fff3c4', 'fffdf0', n=7, round=0.8, contrast=0.5, lift=0.22, grain=None, rise=0.0, shade=0.0, solid=False)
COLD = _Late('2c8f9c', '4fc0bc', '8fe6d2', 'd0fbe6', 'fbfff6', n=7, round=0.8, contrast=0.5, lift=0.22, grain=None, rise=0.0, shade=0.0, solid=False)
PAPER = _Late('9a7f58', 'bfa47a', 'dcc49c', 'eedcbc', 'faf0dc', n=8, round=0.2, contrast=0.6, grain=(3.0, 0.05), rise=0.05, shade=0.22, lift=0.08)
RED = _Late('4a0f18', '751a22', 'a32c2e', 'cc4a3e', 'e87a5e', 'fbb390', n=9, round=0.5, contrast=0.9, grain=(3.0, 0.04), rise=0.10, shade=0.30, rim=0.06)
WHITE = _Late('8e94a8', 'b0b6c6', 'ced3de', 'e6e9ef', 'f8f9fb', n=8, round=0.4, contrast=0.8, grain=(3.0, 0.03), rise=0.08, shade=0.28, lift=0.06)
NAVY = _Late('0e1838', '182656', '263a78', '3a559a', '5a79ba', '8aa6d8', n=9, round=0.45, contrast=0.9, grain=(2.5, 0.05), rise=0.10, shade=0.28)
PLUM = _Late('2a1230', '452048', '643262', '864a7c', 'aa6a98', 'd098ba', n=9, round=0.45, contrast=0.9, grain=(2.5, 0.05), rise=0.10, shade=0.28)


# ------------------------------------------------------------------ light
def _cage(p, y0, y1, r, stuff=BRASS, wide=1):
    """Four bars at the corners of a lamp and a bar across the middle of each side."""
    a, b = 8 - r, 8 + r
    for i, (x, z) in enumerate(((a, a), (b - wide, a), (a, b - wide), (b - wide, b - wide))):
        p.box('bar%d' % i, (x, y0, z), (x + wide, y1, z + wide), stuff, like='bar0' if i else None)


@prop
def lamp():
    p = Prop('lamp')
    p.box('foot', (3, 0, 3), (13, 2, 13), BRASS)
    p.box('sill', (4, 2, 4), (12, 3, 12), BRASS)
    p.box('light', (5, 3, 5), (11, 12, 11), LIGHT, shade=False, sides='n s w e')
    _cage(p, 3, 12, 4)
    p.box('belt', (4, 7, 4), (12, 8, 12), BRASS, sides='n s w e u d')
    p.box('cap', (3, 12, 3), (13, 14, 13), BRASS)
    p.box('crown', (5, 14, 5), (11, 15, 11), BRASS)
    p.box('knob', (7, 15, 7), (9, 16, 9), BRASS)
    return p


@prop
def lamp_small():
    p = Prop('lamp_small')
    p.box('hook', (7, 12, 7), (9, 14, 9), BRASS)
    p.box('cap', (5, 11, 5), (11, 12, 11), BRASS)
    p.box('light', (6, 5, 6), (10, 11, 10), LIGHT, shade=False, sides='n s w e')
    a, b = 5, 11
    for i, (x, z) in enumerate(((a, a), (b - 1, a), (a, b - 1), (b - 1, b - 1))):
        p.box('bar%d' % i, (x, 5, z), (x + 1, 11, z + 1), BRASS, like='bar0' if i else None)
    p.box('foot', (5, 4, 5), (11, 5, 11), BRASS)
    p.box('drop', (7, 3, 7), (9, 4, 9), BRASS)
    return p


@prop
def dome_heart():
    # the lamp under the crown of a dome: a brass rose it hangs from, a ball of warm glass in a girdle, a drop below
    p = Prop('dome_heart')
    p.box('rose', (4, 15, 4), (12, 16, 12), BRASS)
    p.box('neck', (6, 12, 6), (10, 15, 10), BRASS)
    p.box('ball', (4, 4, 4), (12, 12, 12), LIGHT, shade=False)
    p.box('ball_top', (5, 11, 5), (11, 13, 11), LIGHT, shade=False, sides='n s w e u')
    p.box('ball_low', (5, 3, 5), (11, 5, 11), LIGHT, shade=False, sides='n s w e d')
    p.box('girdle', (3, 7, 3), (13, 9, 13), BRASS)
    p.box('drop', (7, 1, 7), (9, 3, 9), BRASS)
    return p


# ------------------------------------------------------------------ the diver's own
@prop
def buoy():
    # a red float with a white belt, a lantern on it under a wire cage, the ring the chain is made fast to
    p = Prop('buoy')
    p.box('ring', (7, 0, 7), (9, 2, 9), IRON)
    p.box('keel', (5, 2, 5), (11, 3, 11), RED)
    p.box('float', (3, 3, 3), (13, 9, 13), RED)
    p.box('deck', (4, 9, 4), (12, 10, 12), RED)
    p.box('light', (6, 10, 6), (10, 14, 10), LIGHT, shade=False, sides='n s w e')
    for i, (x, z) in enumerate(((5, 5), (10, 5), (5, 10), (10, 10))):
        p.box('bar%d' % i, (x, 10, z), (x + 1, 14, z + 1), BRASS, like='bar0' if i else None)
    p.box('cap', (5, 14, 5), (11, 15, 11), BRASS)
    p.box('knob', (7, 15, 7), (9, 16, 9), BRASS)
    w = {'1': (232, 236, 240, 255), '2': (200, 206, 216, 255), '3': (246, 248, 250, 255)}
    for s in 'nswe':
        p.mark('float', s, 0, 2, '3111111112\n1111111122', w)
    return p


def photo_table(tray=False):
    """The photographer's table: a top of dark wood with a tray of bath let into it, a bottle, a red lamp on a bent arm, a line with a clip; under it a drawer."""
    p = Prop('photo_table')
    p.box('top', (0, 10, 0), (16, 12, 16), WOOD)
    p.both('leg_n', (1, 0, 1), (3, 10, 3), WOOD)
    p.both('leg_s', (1, 0, 13), (3, 10, 15), WOOD)
    p.box('drawer', (3, 7, 2), (13, 10, 14), WOOD)
    p.box('shelf', (2, 2, 2), (14, 3, 14), WOOD)
    p.box('box', (4, 3, 5), (9, 6, 11), PLUM)
    p.box('flask', (10, 3, 6), (13, 6, 9), DARK)
    p.box('tray', (1, 12, 5), (10, 13, 13), WHITE)
    p.box('post', (13, 12, 12), (14, 16, 13), BRASS)
    p.box('shade', (11, 15, 9), (15, 18, 13), RED)
    p.box('glow', (12, 14, 10), (14, 15, 12), _RUBY, shade=False)
    p.box('bottle', (12, 12, 3), (14, 15, 5), DARK)
    p.box('cork', (12.5, 15, 3.5), (13.5, 16, 4.5), PAPER)
    k = {'k': (240, 212, 138, 255), 'd': (62, 38, 14, 255)}
    for s in 'n':
        p.mark('drawer', s, 0, 0, 'dddddddddd\nd........d\nd...kk...d', {'d': -0.10, 'k': k['k']})
    # what is in the tray: a dark bath with the red of the lamp lying on it
    def bath(t):
        if t.part == 'tray' and t.side == 'u' and 0 < t.fx < t.fw - 1 and 0 < t.fy < t.fh - 1:
            n = math.hypot(t.x - 9.0, t.z - 11.0)
            return (96 - int(n * 5), 26, 40, 255) if n < 6 else (58, 22, 44, 255) if n < 8 else (44, 20, 44, 255)
    p.over(bath, 'tray')
    return p


_RUBY = _Late('a01a1e', 'd8322a', 'ff6a4a', 'ffb08a', n=5, round=0.8, contrast=0.5, lift=0.2, grain=None, rise=0.0, shade=0.0, solid=False)
PROPS['photo_table'] = photo_table


# ------------------------------------------------------------------ what grows and lies about
def _clam(name, open_):
    """A clam like a fan: five ribs from the hinge in each valve, the middle one highest. Shut, the upper valve lies on the lower one; open, it stands up behind,
    and one sees the mantle and what lies on it."""
    p = Prop(name)
    fan = ((0, 0.0, 0.0), (-22.5, 0.35, 0.6), (22.5, 0.35, 0.6), (-45, 0.75, 2.2), (45, 0.75, 2.2))
    p.box('hinge', (5, 0, 12), (11, 3, 15), SHELL)
    for i, (turn, low, short) in enumerate(fan):
        t = ('y', turn, (8, 0, 13)) if turn else None
        n = {0: 'low', 1: 'low1', 2: "low1'", 3: 'low2', 4: "low2'"}[i]
        p.box(n, (6, 0, 1.0 + round(short)), (10, 2.0 - low * 0.3, 13), SHELL, turn=t, like=n[:-1] if n.endswith("'") else None)
    if open_:
        p.box('mantle', (3, 1.9, 4), (13, 3, 12), FLESH)
        p.box('mantle_lip', (5, 1.9, 2.6), (11, 2.7, 4), FLESH)
        p.box('back', (4, 3, 12.6), (12, 11, 13.4), FLESH)
        for i, (turn, low, short) in enumerate(fan):
            t = ('z', turn, (8, 2, 14)) if turn else None
            n = {0: 'up', 1: 'up1', 2: "up1'", 3: 'up2', 4: "up2'"}[i]
            p.box(n, (6, 2, 13.4), (10, 14 - round(short), 15.4 - low * 0.8), SHELL, turn=t, like=n[:-1] if n.endswith("'") else None)
    else:
        for i, (turn, low, short) in enumerate(fan):
            t = ('y', turn, (8, 0, 13)) if turn else None
            n = {0: 'up', 1: 'up1', 2: "up1'", 3: 'up2', 4: "up2'"}[i]
            p.box(n, (6, 2.15, 0.6 + round(short)), (10, 5.0 - low, 13), SHELL, turn=t, like=n[:-1] if n.endswith("'") else None)
        p.box('crest', (7, 4.8, 5), (9, 5.6, 13), SHELL)

    def rings(q):
        # a rib is lightest along its back; dark rings of growth run across it, and its lip is pale
        if q.part.startswith(('up', 'low', 'crest')):
            along = q.y - 2 if open_ and q.part.startswith('up') else 13.0 - q.z
            v = -0.07 if int(along) in (4, 8) else 0.0
            if q.side in 'ud' or open_ and q.side in 'ns' and q.part.startswith('up'):
                v += 0.05 if 0 < q.fx < q.fw - 1 else -0.06
            if along > 10.2:
                v += 0.06
            return float(v)
        if q.part.startswith('mantle') and q.side == 'u':
            return 0.09 if q.fx in (0, q.fw - 1) or q.fy == 0 else (-0.05 if (q.fx + q.fy) % 5 == 0 else None)
    p.over(rings)
    return p


@prop
def clam():
    return _clam('clam', False)


@prop
def clam_open():
    return _clam('clam_open', True)


@prop
def clam_pearl():
    p = _clam('clam_pearl', True)
    p.box('pearl', (6.5, 2.8, 6), (9.5, 5.8, 9), PEARL)
    return p


# ------------------------------------------------------------------ what somebody lost
def _umbrella_lying(name, cloth, handle, dots=None):
    """An umbrella half open, let fall on its side: eight ribs' worth of cloth about the stick, the point to the west, the crook of its handle to the east."""
    p = Prop(name)
    c = (8, 4, 8)
    p.box('stick', (1, 3.5, 7.5), (15, 4.5, 8.5), IRON, turn=('y', 22.5, c))
    p.box('tip', (0, 3.4, 7.4), (2, 4.6, 8.6), handle, turn=('y', 22.5, c))
    p.box('cloth', (2, 1, 5), (9, 7, 11), cloth, turn=('y', 22.5, c))
    p.box('cloth2', (4, 0, 4), (10, 8, 12), cloth, turn=('y', 22.5, c))
    p.box('cloth3', (7, 0.6, 2.6), (11, 9, 13.4), cloth, turn=('y', 22.5, c), sides='n s w e u d')
    p.box('crook', (14, 3.4, 7.4), (16, 4.6, 8.6), handle, turn=('y', 22.5, c))
    p.box('crook2', (15, 1.4, 7.4), (16, 3.4, 8.6), handle, turn=('y', 22.5, c))

    def folds(q):
        if q.part.startswith('cloth'):
            if q.side in 'we':
                # its ribs, seen from the ends
                a = math.atan2(q.y - 4.0, q.z - 8.0)
                return float(0.07 * math.cos(a * 8.0)) - (0.10 if q.side == 'e' else 0.0)
            k = q.fy if q.side in 'ns' else q.fy
            v = 0.08 if k % 4 == 1 else -0.10 if k % 4 == 3 else 0.0
            if dots and q.part != 'cloth' and (q.fx * 5 + q.fy * 3) % 11 == 0:
                return dots
            return v
    p.over(folds)
    return p


@prop
def lost_umbrella():
    return _umbrella_lying('lost_umbrella', RED, WOOD)


@prop
def lost_letter():
    # an envelope that has lain long, its flap come open, a corner of the sheet out of it
    p = Prop('lost_letter')
    c = (8, 0, 8)
    p.box('back', (2, 0, 4), (13, 1, 12), PAPER, turn=('y', -22.5, c))
    p.box('sheet', (3, 1, 2), (12, 1.4, 7), WHITE, turn=('y', -22.5, c))
    p.box('front', (2, 1.4, 6), (13, 2, 12), PAPER, turn=('y', -22.5, c))
    p.box('seal', (7, 2, 8), (9, 2.6, 10), RED, turn=('y', -22.5, c))

    def lines(q):
        if q.part == 'sheet' and q.side == 'u' and q.z < 6 and q.fy % 2 == 0 and 1 <= q.fx <= 7:
            return -0.22
        if q.part == 'front' and q.side == 'u':
            d = abs(q.fx - (q.fw - 1) / 2)
            if int(d * 0.8) == q.fy or q.fy == 0:
                return -0.10
    p.over(lines)
    return p


@prop
def lost_toy():
    # a tin fish with a key in its side, standing on its keel in the silt a little askew
    p = Prop('lost_toy')
    c = (8, 3, 8)
    t = ('y', 22.5, c)
    p.box('body', (4, 1, 6.5), (11, 6, 9.5), TIN, turn=t)
    p.box('nose', (2, 2, 7), (4, 5, 9), TIN, turn=t)
    p.box('back', (5, 6, 7), (9, 7, 9), TIN, turn=t)
    p.box('rump', (11, 2, 7), (13, 5, 9), TIN, turn=t)
    p.box('tail', (13, 0.5, 7.5), (15, 6.5, 8.5), RED, turn=t)
    p.box('fin', (6, 7, 7.5), (9, 9, 8.5), RED, turn=t)
    p.box('key', (6.5, 3, 5), (8.5, 4, 6.5), BRASS, turn=t)
    p.box('bow', (5.5, 2, 4), (9.5, 5, 5), BRASS, turn=t)

    def scales(q):
        if q.part == 'body' and q.side in 'ns' and 0 < q.fy < q.fh:
            return 0.09 if (q.fx + (q.fy % 2) * 2) % 4 == 0 else -0.05 if (q.fx + (q.fy % 2) * 2) % 4 == 2 else None
        if q.part == 'nose' and q.side in 'ns' and q.fy == 0 and abs(q.x - 3.5) < 0.9:
            return (18, 24, 40, 255)
        if q.part == 'bow' and q.side in 'ns' and q.fy == 1 and q.fx in (1, 2):
            return -0.30
    p.over(scales)
    return p


@prop
def lost_scrap():
    # a heap of brass: a cog, a length of pipe, a bent plate, a valve
    p = Prop('lost_scrap')
    p.box('plate', (2, 0, 3), (11, 1, 13), BRASS, turn=('y', 22.5, (8, 0, 8)))
    p.box('pipe', (3, 1, 9), (13, 4, 12), COPPER, turn=('y', -22.5, (8, 0, 8)))
    p.box('flange', (11, 0.5, 8.5), (13, 4.5, 12.5), BRASS, turn=('y', -22.5, (8, 0, 8)))
    p.box('cog', (5, 1, 3), (11, 2, 9), BRASS)
    p.box('cog2', (5, 1.03, 3), (11, 1.97, 9), BRASS, turn=('y', 45, (8, 1, 6)), like='cog')
    p.box('hub', (7, 2, 5), (9, 3, 7), IRON)
    p.box('bolt', (12, 0, 3), (14, 2, 5), IRON)

    def holes(q):
        if q.part == 'plate' and q.side == 'u' and (q.fx, q.fy) in ((1, 1), (7, 1), (1, 8), (7, 8)):
            return -0.30
        if q.part == 'pipe' and q.side in 'we' and 0 < q.fx < q.fw - 1 and 0 < q.fy < q.fh - 1:
            return (30, 16, 12, 255)
    p.over(holes)
    return p


@prop
def lost_her_umbrella():
    # hers stands upright, stuck in the ground by its point, shut and tied; dark blue with white dots, and a little light goes from it
    p = Prop('lost_her_umbrella')
    p.box('point', (7.5, 0, 7.5), (8.5, 2, 8.5), IRON)
    p.box('low', (7, 2, 7), (9, 5, 9), NAVY)
    p.box('cloth', (6, 4, 6), (10, 13, 10), NAVY)
    p.box('cloth2', (6, 4.03, 6), (10, 12.97, 10), NAVY, turn=('y', 45, (8, 8, 8)), like='cloth')
    p.box('band', (5.8, 8, 5.8), (10.2, 9, 10.2), BRASS)
    p.box('stick', (7.5, 13, 7.5), (8.5, 18, 8.5), WOOD)
    p.box('crook', (7.5, 18, 5.5), (8.5, 19, 8.5), WOOD)
    p.box('crook2', (7.5, 16, 5.5), (8.5, 18, 6.5), WOOD)

    def dots(q):
        if q.part == 'cloth' and q.side in 'nswe':
            if (q.fx, q.fy % 4) in ((1, 1), (3, 3)):
                return (236, 242, 250, 255)
            return 0.05 if q.fx in (0, 3) else -0.04
    p.over(dots)
    return p


TIN = _Late('16414c', '1f6470', '2f8a90', '4fb1ac', '86d4c2', 'c8f2dc', n=9, round=0.5, contrast=1.0, grain=(3.0, 0.03), rise=0.08, shade=0.28, rim=0.05)


# ------------------------------------------------------------------ a table laid
@prop
def table_setting():
    # a plate with a fork and a knife, a cup of tea poured a moment ago
    p = Prop('table_setting')
    p.box('foot', (5, 0, 6), (10, 1, 11), WHITE)
    p.box('plate', (4, 1, 5), (11, 2, 12), WHITE)
    p.box('fork', (2, 0, 5), (3, 0.6, 12), STEEL)
    p.box('knife', (12, 0, 5.5), (13, 0.6, 12), STEEL)
    p.box('saucer', (10, 0, 2), (14, 0.7, 6), WHITE)
    p.box('cup', (10.5, 0.7, 2.5), (13.5, 3.7, 5.5), WHITE)
    p.box('ear', (13.5, 1.6, 3.5), (14.5, 3, 4.5), WHITE)

    def glaze(q):
        if q.part == 'plate' and q.side == 'u':
            e = min(q.fx, q.fw - 1 - q.fx, q.fy, q.fh - 1 - q.fy)
            return (72, 118, 176, 255) if e == 0 and (q.fx + q.fy) % 2 == 0 else -0.07 if e == 1 else None
        if q.part == 'cup' and q.side == 'u':
            return (126, 66, 26, 255) if q.fx == 1 and q.fy == 1 else (150, 84, 38, 255) if 0 < q.fx < q.fw else None
        if q.part == 'cup' and q.side in 'nswe' and q.fy == 1:
            return (72, 118, 176, 255)
    p.over(glaze)
    return p


@prop
def table_setting_letter():
    # a plate with nothing on it but a letter, not opened
    p = Prop('table_setting_letter')
    p.box('foot', (5, 0, 5), (11, 1, 11), WHITE)
    p.box('plate', (4, 1, 4), (12, 2, 12), WHITE)
    p.box('letter', (4, 2, 5.5), (12, 2.7, 10.5), PAPER, turn=('y', -22.5, (8, 2, 8)))
    p.box('seal', (7, 2.7, 7), (9, 3.2, 9), RED, turn=('y', -22.5, (8, 2, 8)))
    p.box('fork', (2, 0, 4), (3, 0.6, 11), STEEL)

    def glaze(q):
        if q.part == 'plate' and q.side == 'u':
            e = min(q.fx, q.fw - 1 - q.fx, q.fy, q.fh - 1 - q.fy)
            return (72, 118, 176, 255) if e == 0 and (q.fx + q.fy) % 2 == 0 else -0.07 if e == 1 else None
        if q.part == 'letter' and q.side == 'u' and int(abs(q.fx - (q.fw - 1) / 2) * 0.7) == q.fh - 1 - q.fy:
            return -0.12
    p.over(glaze)
    return p


@prop
def table_setting_middle():
    # what stands in the middle: a teapot in its cosy and a candle burning down
    p = Prop('table_setting_middle')
    p.box('stand', (3, 0, 5), (10, 1, 12), WOOD)
    p.box('pot', (4, 1, 6), (9, 5, 11), COSY)
    p.box('lid', (5, 5, 7), (8, 6, 10), WHITE)
    p.box('knob', (6, 6, 8), (7, 7, 9), WHITE)
    p.box('spout', (2, 3, 8), (4, 4, 9), WHITE)
    p.box('spout2', (1.5, 4, 8), (2.5, 5, 9), WHITE)
    p.box('ear', (9, 2, 8), (11, 4, 9), WHITE)
    p.box('dish', (10.5, 0, 2.5), (14.5, 1, 6.5), BRASS)
    p.box('candle', (11.5, 1, 3.5), (13.5, 6, 5.5), WHITE)
    p.box('flame', (12, 6, 4), (13, 8, 5), LIGHT, shade=False)

    def knit(q):
        if q.part == 'pot' and q.side in 'nswe':
            return 0.08 if (q.fx + q.fy) % 2 == 0 else -0.06
    p.over(knit)
    return p


STEEL = _Late('3e4858', '667284', '92a0ae', 'c0cad2', 'eef2f4', n=8, round=0.3, contrast=0.8, grain=None, rise=0.0, shade=0.2, lift=0.08)
COSY = _Late('5a1f28', '8a3338', 'b8504a', 'dd7f64', 'f6b890', n=9, round=0.6, contrast=0.9, grain=(1.5, 0.05), rise=0.05, shade=0.25)


# ------------------------------------------------------------------ pipes, chains, frames
@prop
def pipe():
    p = Prop('pipe')
    p.box('tube', (4, 0, 4), (12, 16, 12), BRASS, sides='n s w e u d')
    p.box('flange', (3, 0, 3), (13, 2, 13), BRASS)
    p.box('flange2', (3, 14, 3), (13, 16, 13), BRASS)

    def bolts(q):
        if q.part.startswith('flange') and q.side in 'nswe' and q.fy == (0 if q.part == 'flange2' else 1) and q.fx in (1, 4, 5, 8):
            return 0.12 if q.fx in (1, 4) else -0.14
        if q.part == 'tube' and q.side in 'nswe':
            # it is round: light on the left third, dark to the right
            return (0.10, 0.12, 0.05, 0.0, -0.02, -0.06, -0.10, -0.12)[q.fw - 1 - q.fx] if q.fw == 8 else None
        if q.part.startswith('tube') and q.side in 'ud' and 1 < q.fx < 6 and 1 < q.fy < 6:
            return (28, 16, 10, 255)
    p.over(bolts)
    return p


@prop
def chain():
    # links as thick as a wrist, each at right angles to the next; two to a block, and they hold on to those of the next block
    p = Prop('chain')
    for i, (y, flat) in enumerate(((-2, 'x'), (6, 'z'))):
        for j, (a, b) in enumerate((((5, y, 7), (11, y + 2, 9)), ((5, y + 10, 7), (11, y + 12, 9)), ((5, y + 2, 7), (7, y + 10, 9)), ((9, y + 2, 7), (11, y + 10, 9)))):
            if flat == 'z':
                a, b = (a[2], a[1], a[0]), (b[2], b[1], b[0])
            n = '%s%d' % (flat, j)
            p.box(n, a, b, IRON, like={1: flat + '0', 3: flat + '2'}.get(j))

    def rust(q):
        from deep_prop import np
        import form
        r = form.noise3(np.array([[q.x, q.y, q.z]]), 2.2, 5)[0]
        if r > 0.70:
            return (108, 62, 40, 255) if r > 0.78 else (84, 58, 48, 255)
    p.over(rust)
    return p


@prop
def frame():
    # a frame for a photograph, against the south side of its block: a rail of brass, a mount of paper
    p = Prop('frame')
    p.box('top', (0, 13, 14.5), (16, 15, 16), WOOD)
    p.box('low', (0, 1, 14.5), (16, 3, 16), WOOD)
    p.box('left', (0, 3, 14.5), (2, 13, 16), WOOD)
    p.box('right', (14, 3, 14.5), (16, 13, 16), WOOD, like='left')
    p.box('mount', (1, 2, 15.3), (15, 14, 15.9), PAPER, sides='n s')

    def gilt(q):
        inner = q.part == 'top' and q.fy == 1 or q.part == 'low' and q.fy == 0
        if q.side == 'n' and (inner and 1 <= q.fx <= 14 or q.part in ('left', 'right') and q.fx == 0):
            return (216, 178, 90, 255) if (q.fx + q.fy) % 3 else (240, 212, 138, 255)
        if q.side == 'n' and q.part in ('top', 'low') and q.fx in (0, 15):
            return 0.08
    p.over(gilt)
    return p


# ------------------------------------------------------------------ what only the arm lifts
WORN = _Late('3c3230', '5d4d44', '83705f', 'ab977f', 'cfbea2', 'ebe0c8', n=9, round=0.45, contrast=0.9, grain=(2.4, 0.07), rise=0.12, shade=0.34, lift=0.02)
HAIR = _Late('4a2a14', '74451e', 'a0682c', 'c9903f', 'e6ba66', 'f6dea0', n=9, round=0.5, contrast=0.95, grain=(1.6, 0.09), rise=0.10, shade=0.32)
GOWN = _Late('143640', '1f525c', '2f7378', '4c9891', '7dbdac', 'b6dec8', n=9, round=0.4, contrast=0.9, grain=(2.4, 0.06), rise=0.12, shade=0.32)


@prop
def figurehead():
    # the woman from the bow of a ship: she leans out over the water with her chin up, her hair blown back, a shell held to her breast, her gown ending in a scroll
    p = Prop('figurehead')
    p.box('scroll', (5, 0, 7), (11, 4, 14), WORN)
    p.box('scroll2', (6, 0, 5), (10, 2, 7), WORN)
    p.box('curl', (6, 4, 11), (10, 7, 15), GOWN)
    p.box('skirt', (4, 3, 5), (12, 9, 11), GOWN)
    p.box('hip', (5, 8, 4), (11, 12, 9), GOWN)
    p.box('breast', (5, 12, 3), (11, 17, 8), GOWN)
    p.box('neck', (7, 17, 4), (9, 18, 7), WORN)
    p.box('head', (6, 18, 2.6), (10, 22, 6.6), WORN)
    p.box('hair', (5.6, 20, 3.4), (10.4, 23, 8.4), HAIR)
    p.box('hair2', (6, 15, 7), (10, 21, 10), HAIR)
    p.box('hair3', (6.6, 12, 8.6), (9.4, 17, 11.6), HAIR)
    p.both('arm', (3, 12, 3.4), (5, 17, 6.4), WORN)
    p.both('hand', (4, 13, 1), (7, 15, 4), WORN)
    p.box('shell', (6, 12.6, 0.6), (10, 15.6, 2.6), SHELL)

    def worn(q):
        if q.part == 'head' and q.side == 'n':
            x = q.fw - 1 - q.fx
            return {(0, 1): -0.20, (3, 1): -0.20, (0, 0): 0.05, (3, 0): 0.05, (1, 3): (168, 98, 84, 255), (2, 3): (168, 98, 84, 255), (1, 2): 0.06, (2, 2): -0.05}.get((x, q.fy))
        if q.part in ('skirt', 'hip', 'breast') and q.side in 'nswe':
            v = 0.06 if q.fx % 3 == 0 else -0.06 if q.fx % 3 == 2 else 0.0
            if q.part == 'skirt' and q.fy == q.fh - 1 or q.part == 'breast' and q.fy == 0:
                return (214, 178, 96, 255)
            return float(v)
        if q.part.startswith('hair'):
            return 0.07 if (q.fx + q.fy // 3) % 3 == 0 else -0.06 if (q.fx + q.fy // 3) % 3 == 2 else None
        if q.part == 'shell' and q.side in 'nu':
            return 0.06 if q.fx % 2 else -0.05
    p.over(worn)
    return p


@prop
def ship_bell():
    p = Prop('ship_bell')
    p.both('post', (1, 0, 6), (3, 14, 10), WOOD)
    p.both('shoe', (0, 0, 5), (4, 2, 11), WOOD)
    p.box('beam', (0, 13, 6.5), (16, 16, 9.5), WOOD)
    p.box('yoke', (6, 12, 6.8), (10, 13, 9.2), IRON)
    p.box('crown', (6, 10.5, 6), (10, 12, 10), BRASS)
    p.box('dome', (5, 9, 5), (11, 11, 11), BRASS)
    p.box('body', (5.4, 5, 5.4), (10.6, 9, 10.6), BRASS)
    p.box('waist', (4.6, 3.5, 4.6), (11.4, 5.5, 11.4), BRASS)
    p.box('lip', (4, 2, 4), (12, 3.6, 12), BRASS)
    p.box('tongue', (7.3, 1, 7.3), (8.7, 4, 8.7), IRON)
    p.box('rope', (7.6, -0.5, 7.6), (8.4, 1, 8.4), PAPER)

    def years(q):
        # green has come out on the bronze, below more than above; a line cast round it, and a worn name
        from deep_prop import np
        import form
        if q.part in ('crown', 'dome', 'body', 'waist', 'lip'):
            r = form.noise3(np.array([[q.x, q.y, q.z]]), 2.6, 11)[0]
            if q.part == 'body' and q.side in 'nswe' and q.fy == 1:
                return -0.10
            if r > 0.74 - (12 - q.y) * 0.012:
                return (92, 148, 122, 255) if r > 0.82 else (112, 138, 96, 255)
            if q.part == 'waist' and q.side == 'n' and q.fy == 0 and q.fx in (1, 2, 4, 5):
                return -0.18
    p.over(years)
    return p


@prop
def tall_clock():
    # a clock out of somebody's hall: a plinth, a long case with a pane before the pendulum, a hood with a dial that has no hands
    p = Prop('tall_clock')
    p.box('foot', (2, 0, 3), (14, 2, 13), WOOD)
    p.box('plinth', (3, 2, 4), (13, 6, 13), WOOD)
    p.box('case', (4, 6, 5), (12, 15, 13), WOOD)
    p.box('ledge', (3, 14, 4), (13, 16, 13), WOOD)
    p.box('hood', (3.5, 16, 4.5), (12.5, 23, 13), WOOD)
    p.box('cornice', (2, 22, 3), (14, 24, 13), WOOD)
    p.box('arch', (5, 24, 4), (11, 25, 12), WOOD)
    p.box('ball', (7, 25, 6), (9, 27, 8), BRASS)
    p.both('horn', (2.4, 24, 4), (4.4, 26, 6), BRASS)

    def works(q):
        if q.part == 'case' and q.side == 'n':
            x, y = q.fw - 1 - q.fx, q.fy
            if 2 <= x <= 5 and 1 <= y <= 7:
                # behind the pane: the dark, the rod, the bob hanging a little to the left
                if (x, y) in ((3, 5), (4, 5), (3, 6), (4, 6)):
                    return (232, 196, 104, 255) if (x, y) == (3, 5) else (190, 146, 62, 255)
                if x == 4 and y < 5:
                    return (150, 112, 52, 255)
                return (24, 26, 40, 255) if x + y != 6 else (60, 74, 96, 255)
            if 1 <= x <= 6 and 0 <= y <= 8:
                return -0.10
        if q.part == 'hood' and q.side == 'n':
            x, y = q.fw - 1 - q.fx, q.fy
            r = math.hypot(x - 4.0, y - 3.0)
            if r <= 3.2:
                if (x, y) in ((4, 0), (4, 6), (1, 3), (7, 3)):
                    return (74, 50, 30, 255)
                if r > 2.6:
                    return (196, 150, 66, 255)
                return (120, 86, 48, 255) if (x, y) == (4, 3) else (240, 228, 200, 255) if x + y < 8 else (222, 206, 172, 255)
        if q.part == 'plinth' and q.side == 'n' and (q.fy in (0, 3) or q.fx in (1, 8)):
            return -0.08 if q.fy else 0.05
    p.over(works)
    return p


EBONY = _Late('09090f', '12131b', '1c1d28', '292a37', '3b3c4b', '5c5e70', n=9, round=0.35, contrast=0.9, grain=(4.0, 0.02), rise=0.05, shade=0.28, rim=0.07)
IVORY = _Late('a89a84', 'cbbfa6', 'e6dcc6', 'f6f0e0', 'fffdf4', n=8, round=0.1, contrast=0.4, grain=None, rise=0.0, shade=0.12, lift=0.10)
PLATE = _Late('5a3a14', '87602a', 'b08a42', 'cfac60', 'e8cf90', n=9, round=0.2, contrast=0.7, grain=(3.0, 0.04), rise=0.0, shade=0.24)


@prop
def piano():
    # a grand piano, its lid up as for a concert. One plays standing to the north of it: the bass is on the left hand, which is the east, and there the lid has its hinges;
    # the treble side draws in by steps towards the tail. The upper row of keys is a texel to each half tone, so that what one touches is what one hears
    p = Prop('piano')
    steps = ((-5, 6, 14), (-3, 14, 20), (1, 20, 25), (6, 25, 29))                      # how far to the west the body reaches between two depths
    for i, (x, a, b) in enumerate(steps):
        p.box('case%d' % i, (x, 8, a), (21, 13, b), EBONY)
        p.box('rim%d' % i, (x, 13, a), (x + 1, 14.5, b), EBONY)
        if i:
            p.box('step%d' % i, (steps[i - 1][0] + 1, 13, a - 1), (x + 1, 14.5, a), EBONY, sides='n s u')
    p.box('tail', (10, 8, 29), (19, 13, 31), EBONY)
    p.box('rimt', (10, 13, 30), (19, 14.5, 31), EBONY)
    p.box('rimt1', (6, 13, 28), (11, 14.5, 29), EBONY)
    p.box('rimt2', (10, 13, 29), (11, 14.5, 30), EBONY)
    p.box('rimt3', (18, 13, 29), (19, 14.5, 30), EBONY)
    p.box('rimt4', (18, 13, 28), (21, 14.5, 29), EBONY)
    p.box('spine', (20, 13, 6), (21, 14.5, 28), EBONY)
    # the keys between their cheeks, the board over them, the desk with a sheet on it
    p.box('bed', (-5, 8, 0), (21, 10, 6), EBONY)
    p.both('cheek', (-5, 10, 0), (-3, 13, 6), EBONY)
    p.box('keys', (-3, 10, 0.5), (19, 11, 5), IVORY)
    p.box('board', (-3, 10, 4.6), (19, 14.5, 6), EBONY)
    p.box('top', (-5, 13, 5), (21, 14.5, 7), EBONY)
    p.box('desk', (1, 14.5, 7.4), (15, 21, 8.2), EBONY, turn=('x', 22.5, (8, 14.5, 8)))
    p.box('sheet', (4, 15.2, 7.0), (12, 20.2, 7.4), PAPER, turn=('x', 22.5, (8, 14.5, 8)))
    for i, (x, a, b) in enumerate(((-5, 12, 14), (-3, 14, 20), (1, 20, 25), (6, 25, 29), (10, 29, 31))):
        p.box('lid%d' % i, (x, 14.6, a), (21 if i < 4 else 19, 15.6, b), EBONY, turn=('z', -45, (21, 14.6, 16)))
    p.box('stick', (-2.6, 14.5, 15.4), (-1.6, 32, 16.4), BRASS, turn=('z', -22.5, (-2.1, 14.5, 15.9)))
    for i, (x, z) in enumerate(((-4, 1.5), (17, 1.5), (13, 24.5))):
        p.box('leg%d' % i, (x, 4, z), (x + 3, 8, z + 3), EBONY, like='leg0' if i else None)
        p.box('shin%d' % i, (x + 0.5, 1, z + 0.5), (x + 2.5, 4, z + 2.5), EBONY, like='shin0' if i else None)
        p.box('wheel%d' % i, (x + 0.5, 0, z + 0.5), (x + 2.5, 1, z + 2.5), BRASS, like='wheel0' if i else None)
    p.both('lyre', (6, 2, 5), (7, 8, 6), EBONY)
    p.box('foot', (5, 1, 4.6), (11, 2.2, 6.4), EBONY)
    p.box('pedal', (6, 1.2, 2.6), (7, 2, 4.6), BRASS); p.box('pedal1', (7.5, 1.2, 2.6), (8.5, 2, 4.6), BRASS, like='pedal'); p.box('pedal2', (9, 1.2, 2.6), (10, 2, 4.6), BRASS, like='pedal')
    BLACK, WANTING = (2, 4, 6, 9, 11), 8                                              # of the twelve, told from the left hand, where the first is an E; and the C the tune wants

    def works(q):
        if q.part == 'keys' and q.side == 'u':
            n = int(18.0 - math.floor(q.x))                                           # from the east end: 0 is the lowest
            if q.z > 2.6 and n % 12 in BLACK:
                return (30, 26, 38, 255) if q.z > 3.6 else (52, 46, 60, 255)
            if n == WANTING:
                return (232, 196, 134, 255) if q.z > 1.6 else (214, 170, 104, 255)            # yellow and hollow: struck more often than the rest
            return -0.10 if n % 2 and q.z < 2.6 else 0.02
        if q.part == 'keys' and q.side == 'n':
            return -0.14 if int(18.0 - math.floor(q.x)) % 2 else 0.0
        if q.part == 'board' and q.side == 'n' and q.fy == 1 and 8 <= q.fx <= 13:
            return (216, 178, 90, 255) if q.fx in (8, 10, 11, 13) else (150, 112, 52, 255)      # the maker's name, worn
        if (q.part.startswith('case') or q.part == 'tail') and q.side == 'u':
            # a frame of iron, gilded; the strings, copper to the left hand and steel to the right; the dampers across them in a row
            if q.z < 8:
                return (150, 40, 44, 255) if q.z < 7 else (70, 48, 30, 255)
            if 8 <= q.z < 9.5:
                return (196, 176, 130, 255) if int(q.x) % 2 else (92, 70, 40, 255)
            if 9.5 <= q.z < 11:
                return (30, 26, 34, 255) if int(q.x) % 2 else (62, 54, 58, 255)
            bar = (q.x + q.z * 0.25) % 7.0
            if bar < 1.0:
                return (207, 172, 96, 255)
            wire = int(q.x) % 2
            if q.x > 12:
                return (190, 112, 66, 255) if wire else (110, 62, 40, 255)
            return (206, 206, 196, 255) if wire else (128, 104, 66, 255)
        if q.part.startswith('lid') and q.side == 'd':
            # the strings are seen in its polish
            return (84, 62, 46, 255) if (int(q.x) + int(q.z) // 3) % 4 == 0 else (52, 40, 38, 255)
        if q.part == 'sheet' and q.side == 'n':
            x, y = q.fx, q.fy
            if y in (1, 3) and 0 < x < q.fw - 1:
                return (92, 84, 84, 255) if (x, y) in ((2, 1), (4, 1), (5, 1), (1, 3), (3, 3), (6, 3)) else (206, 188, 156, 255)
        if q.part == 'desk' and q.side == 'n' and (q.fx in (0, q.fw - 1) or q.fy == 0):
            return 0.12
    p.over(works)
    return p


def _wheel(name, turned):
    """The wheel a ship was steered by, on its post: a hoop of eight staves, spokes that go out through it into handles, a brass boss."""
    p = Prop(name)
    c = (8, 11, 6)
    p.box('foot', (4, 0, 6), (12, 2, 13), WOOD)
    p.box('post', (6, 2, 8), (10, 11, 12), WOOD)
    p.box('head', (5, 9, 7.5), (11, 13, 12), WOOD)
    p.box('boss', (6.5, 9.5, 4), (9.5, 12.5, 8), BRASS)
    r, half = 6.0, 6.0 * 0.41421
    at = 22.5 if turned else 0.0
    n = 0
    for a in (at, at - 45 if turned else 45):
        for sx, sy in ((0, 1), (0, -1), (-1, 0), (1, 0)):
            d = 1.0 - (0.04 if a != at else 0.0)
            if sy:
                lo, hi = (8 - half, 11 + (r - 1.6 if sy > 0 else -r), 6 - d), (8 + half, 11 + (r if sy > 0 else -r + 1.6), 6 + d)
            else:
                lo, hi = (8 + (r - 1.6 if sx > 0 else -r), 11 - half, 6 - d), (8 + (r if sx > 0 else -r + 1.6), 11 + half, 6 + d)
            p.box('stave%d' % n, lo, hi, WOOD, turn=('z', a, c) if a else None, like=None if n in (0, 2) else ('stave0' if sy else 'stave2'))
            n += 1
        p.box('spoke%d' % n, (7.5, 2.5, 5.4), (8.5, 19.5, 6.6), WOOD, turn=('z', a, c) if a else None, like=None if n == 4 else 'spoke4')
        p.box('spokf%d' % n, (-0.5, 10.5, 5.42), (16.5, 11.5, 6.58), WOOD, turn=('z', a, c) if a else None, like=None if n == 4 else 'spokf4')

    def grip(q):
        if q.part.startswith('spoke') and q.side in 'nswe' and (q.fy < 3 or q.fy > q.fh - 4):
            return 0.12 if q.fy in (0, q.fh - 1) else 0.05
        if q.part.startswith('spokf') and (q.fx < 3 or q.fx > q.fw - 4):
            return 0.08
        if q.part == 'boss' and q.side == 'n' and q.fx == 1 and q.fy == 1:
            return -0.25
        if q.part.startswith('stave') and q.side == 'n':
            return (190, 146, 62, 255) if (q.fy == 1 and q.fh == 2 or q.fx == (0 if q.fw == 2 else -1)) and (q.fx + q.fy) % 5 == 0 else None
    p.over(grip)
    return p


@prop
def ship_wheel():
    return _wheel('ship_wheel', False)


@prop
def ship_wheel_turned():
    return _wheel('ship_wheel_turned', True)


# ------------------------------------------------------------------ in the hand
def held(name, thirdr, first, **kw):
    """A thing that is solid only in a hand: how it is held by others' eyes and by one's own; the left hand mirrors the right."""
    p = Prop(name, kind='item')
    j = lambda t: {'rotation': t[0], 'translation': t[1], 'scale': [t[2]] * 3}
    l = lambda t: j(([t[0][0], -t[0][1], -t[0][2]], [t[1][0], t[1][1], t[1][2]], t[2]))
    p.extra = {'parent': 'minecraft:block/block', 'display': {'thirdperson_righthand': j(thirdr), 'thirdperson_lefthand': l(thirdr), 'firstperson_righthand': j(first), 'firstperson_lefthand': l(first)}}
    return p


@prop
def camera_held():
    # a box of dark wood bound in brass, its lens in a heavy ring, a finder on top, a shutter one presses with a finger
    p = held('camera_held', ([75, 0, 0], [0, 2, 1.5], 0.5), ([0, 10, 0], [0.6, 2.6, -1.0], 0.42))
    p.box('body', (2, 3, 6), (14, 11, 12), WOOD)
    p.box('lid', (2, 11, 6), (14, 12, 12), BRASS)
    p.box('floor', (2, 2, 6), (14, 3, 12), BRASS)
    p.box('ring', (4, 3, 4), (12, 11, 6), BRASS)
    p.box('tube', (5, 4, 2), (11, 10, 4), BRASS)
    p.box('finder', (9, 12, 7), (13, 15, 12), WOOD)
    p.box('press', (4, 12, 8), (6, 13, 10), RED)
    p.both('lug', (1, 8, 8), (2, 10, 10), BRASS)

    def lens(q):
        if q.part == 'tube' and q.side == 'n':
            x, y = q.fw - 1 - q.fx, q.fy
            r = math.hypot(x - 2.5, y - 2.5)
            if r < 2.6:
                return (238, 252, 246, 255) if (x, y) in ((1, 1), (2, 1), (1, 2)) else (22, 104, 122, 255) if x + y < 5 else (12, 58, 78, 255) if r < 2 else (16, 78, 98, 255)
        if q.part == 'finder' and q.side in 'ns' and 0 < q.fx < q.fw - 1 and q.fy == 1:
            return (150, 214, 206, 255)
        if q.part == 'body' and q.side == 's':
            x, y = q.fw - 1 - q.fx, q.fy
            if 3 <= x <= 8 and 2 <= y <= 5:
                return (190, 146, 62, 255) if x in (3, 8) or y in (2, 5) else (28, 40, 60, 255)
        if q.part == 'ring' and q.side == 'n' and (q.fx, q.fy) in ((0, 0), (7, 0), (0, 7), (7, 7)):
            return -0.25
    p.over(lens)
    return p


def _shut(name, cloth, hook, dots=False):
    p = held(name, ([-80, 0, 0], [0, 1.5, -4.0], 0.8), ([-52, 0, 0], [0.4, 3.4, -1.6], 0.6))
    p.box('stick', (7.5, 1, 7.5), (8.5, 9, 8.5), hook)
    p.box('crook', (7.5, 0, 5.5), (8.5, 1, 8.5), hook)
    p.box('crook2', (7.5, 1, 5.5), (8.5, 3, 6.5), hook)
    p.box('cloth', (6, 9, 6), (10, 18, 10), cloth)
    p.box('cloth2', (6, 9.03, 6), (10, 17.97, 10), cloth, turn=('y', 45, (8, 8, 8)), like='cloth')
    p.box('high', (7, 18, 7), (9, 21, 9), cloth)
    p.box('band', (5.8, 12, 5.8), (10.2, 13, 10.2), BRASS)
    p.box('point', (7.5, 21, 7.5), (8.5, 23, 8.5), IRON)

    def folds(q):
        if q.part == 'cloth' and q.side in 'nswe':
            if dots and (q.fx, q.fy % 4) in ((1, 1), (3, 3)):
                return (236, 242, 250, 255)
            return 0.06 if q.fx in (0, 3) else -0.05
    p.over(folds)
    return p


def _open(name, cloth, hook, dots=False):
    """Open over one's head: four steps of cloth on a stick, points at its rim, ribs underneath."""
    p = held(name, ([80, 0, 0], [0, 1.0, 6.0], 1.0), ([-6, 0, 8], [1.6, 7.5, 0.5], 0.9))
    p.box('stick', (7.5, 1, 7.5), (8.5, 21, 8.5), hook)
    p.box('crook', (7.5, 0, 5.5), (8.5, 1, 8.5), hook)
    p.box('crook2', (7.5, 1, 5.5), (8.5, 3, 6.5), hook)
    p.box('point', (7.5, 22, 7.5), (8.5, 24, 8.5), IRON)
    p.box('top', (5, 21, 5), (11, 22, 11), cloth)
    p.box('b1', (2, 20, 4), (14, 21.02, 12), cloth); p.box('b2', (4, 20, 2), (12, 20.98, 14), cloth)
    p.box('c1', (-1, 19, 3), (17, 20.04, 13), cloth); p.box('c2', (3, 19, -1), (13, 20.01, 17), cloth); p.box('c3', (1, 19, 1), (15, 19.97, 15), cloth)
    p.box('d1', (-3, 18, 4), (19, 19.05, 12), cloth); p.box('d2', (4, 18, -3), (12, 19.02, 19), cloth); p.box('d3', (0, 18, 0), (16, 18.98, 16), cloth)
    for i, (x, z) in enumerate(((-3, 7), (17, 7), (7, -3), (7, 17), (0, 0), (14, 0), (0, 14), (14, 14))):
        p.box('drop%d' % i, (x, 17, z), (x + 2, 18, z + 2), cloth, like='drop0' if i else None)

    def cloth_(q):
        if q.part[0] in 'bcdt' and len(q.part) <= 3:
            a = math.atan2(q.z - 8.0, q.x - 8.0)
            k = abs(((a / (math.pi / 4)) % 1.0) - 0.5)                         # how near the seam between two ribs
            if q.side == 'u' and dots and (int(q.x) * 3 + int(q.z) * 5) % 13 == 0:
                return (236, 242, 250, 255)
            v = 0.07 if k < 0.2 else -0.08 if k > 0.42 else 0.0
            # underneath it is dark, and the ribs show
            return float(v - (0.22 if q.side == 'd' and k <= 0.42 else 0.0) + (0.20 if q.side == 'd' and k > 0.42 else 0.0))
    p.over(cloth_)
    return p


@prop
def umbrella_shut():
    return _shut('umbrella_shut', RED, WOOD)


@prop
def umbrella_open():
    return _open('umbrella_open', RED, WOOD)


@prop
def her_umbrella_shut():
    return _shut('her_umbrella_shut', NAVY, BRASS, True)


@prop
def her_umbrella_open():
    return _open('her_umbrella_open', NAVY, BRASS, True)


import deep2_props                                              # (those of the fourth and fifth layer; they put themselves into PROPS)
import deep3_props                                              # (and those of the last two)
