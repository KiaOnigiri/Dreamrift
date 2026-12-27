"""The Angler, made as the game would make it: a texel of its is a quarter of a block (SilenceRenderers.Angler draws it four times as large as it is told here), a head of a few boxes that leans open over a
jaw sunk in the ground, teeth of one box each, a rod out of four, fins of one sheet.
    python3 tools/deep_angler.py              its geometry into AnglerModel.java, its skin
    python3 tools/deep_angler.py look out.png"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from deep_plain import *
from deep_plain import _hash

HIDE = T('211c29', '352e3f', '433b50', '51485f', '61576e', '776c82', '978b9f')
MAW = T('180c14', '2a1320', '421d2e', '5e2c3c', '80464f')
TOOTH = T('7a5630', 'b48d52', 'e0ca94', 'f8f0d6')
HORN = T('4a3f42', '6b5d5a', '8f8074', 'b5a692')
ROD = T('2e2836', '453d50', '5f566a')
EYE, DARK = T('5f9a94', 'a9dcd0', 'e4fbf0'), rgb('0d0a12')
SILT = rgb('16121c')
# the teeth: how far to the side, how high, how far they lean over; and those along the sides: how far back, how high
STAKES = ((-7, 3, -9), (-4, 5, 7), (0, 2, -5), (3, 5, 8), (6, 4, 6))
POSTS = ((-12, 4), (-8, 3), (-4, 2))
FANGS = ((-7, 4, 4), (-3, 6, -3), (1, 4, 3), (5, 5, -4))
TUSKS = ((-11, 4), (-7, 3), (-3, 2))

m = Great('AnglerModel', 128, 64)
m.part('all', None, (0, 24, 0))
m.note('the lower jaw: only its rim shows over the silt, and inside it is no floor to be made out')
m.part('jaw', 'all')
m.box('jaw', 'lip', (-8, -2, -18), (16, 3, 3))
m.box('jaw', 'rim', (6, -2, -15), (2, 3, 16))
m.box('jaw', 'rim_', (-8, -2, -15), (2, 3, 16), like='rim', mirror=True)
m.box('jaw', 'floor', (-6, -0.25, -15), (12, 0, 16))
m.note('its teeth stand out of the silt like the stakes of an old fence')
for i, (x, h, lean) in enumerate(STAKES):
    m.part('stake%d' % i, 'all', (x + 0.5, -2, -16.5), (8, 0, lean)); m.box('stake%d' % i, 'stake%d' % i, (-0.5, -h, -0.5), (1, h + 1, 1))
for i, (z, h) in enumerate(POSTS):
    m.pair('post%d' % i, 'all', (7, -2, z), (0, 0, 8), [('post%d' % i, (-0.5, -h, -0.5), (1, h + 1, 1))])
m.note('the head over it, hinged at the back of the mouth; its teeth hang from it')
m.part('head', 'all', (0, -3, 0))
m.box('head', 'skull', (-8, -5, -15), (16, 5, 16))
m.box('head', 'dome', (-6, -8, -11), (12, 3, 12))
for i, (x, h, lean) in enumerate(FANGS):
    m.part('fang%d' % i, 'head', (x + 0.5, 0, -14.4), (-8, 0, lean)); m.box('fang%d' % i, 'fang%d' % i, (-0.5, -1, -0.5), (1, h + 1, 1))
for i, (z, h) in enumerate(TUSKS):
    m.pair('tusk%d' % i, 'head', (6.5, 0, z), (0, 0, -8), [('tusk%d' % i, (-0.5, -1, -0.5), (1, h + 1, 1))])
m.note('a brow on each side: in it an eye, and on it a horn')
m.pair('brow', 'head', (5, -5, -11), (0, 0, 0), [('brow', (-2, -4, -2), (4, 4, 5))])
m.pair('eyelid', 'brow', (0, -3, -2), (0, 0, 0), [('eyelid', (-2, 0, -0.5), (4, 1, 1))])
m.pair('horn', 'brow', (0.5, -4, 0.5), (-18, 0, 14), [('horn', (-1, -3, -1), (2, 3, 2)), ('tip', (0, -5, 0), (1, 2, 1))])
m.note('skin that hangs in a fringe from its lips, and the skin of its cheeks, stretched between the jaws as long as it gapes')
m.pair('fringe', 'head', (8, 0, 0), (0, 0, -8), [('fringe', (0, 0, -14), (0, 2, 14))])
m.pair('cheek', 'all', (7, -3, 0), (0, 0, 0), [('cheek', (0, -7, -13), (0, 14, 13))])
m.note('the rod grows out of its brow, over the mouth, and lets the line down before the teeth')
m.part('rod', 'head', (0, -8, -4), (78.5, 0, 0)); m.box('rod', 'rod', (-1, -7, -1), (2, 8, 2))
m.part('rodb', 'rod', (0, -7, 0), (34.4, 0, 0)); m.box('rodb', 'rodb', (-0.5, -6, -0.5), (1, 6, 1))
m.part('rodc', 'rodb', (0, -6, 0), (31.5, 0, 0)); m.box('rodc', 'rodc', (-0.5, -6, -0.5), (1, 6, 1))
m.part('rodd', 'rodc', (0, -6, 0), (25.8, 0, 0)); m.box('rodd', 'rodd', (-0.5, -4, -0.5), (1, 4, 1))
m.part('line', 'rodd', (0, -4, 0), (-114.6, 0, 0)); m.box('line', 'line', (-0.5, 0, -0.5), (1, 12, 1))
m.note('what is behind it, going back into the dark: a sack of a body, a crooked sail, a tail')
m.part('body', 'all', (0, -5, 1), (-3, 0, 0))
m.box('body', 'sack', (-7, -6, 0), (14, 11, 10))
m.box('body', 'hump', (-5, -8, 1), (10, 2, 8))
m.part('back', 'body', (0, 0, 9), (3, 0, 0)); m.box('back', 'back', (-5, -5, 0), (10, 9, 9))
m.part('stalk', 'back', (0, 0, 8)); m.box('stalk', 'stalk', (-2, -3, 0), (4, 5, 6))
m.part('fan', 'stalk', (0, -0.5, 5)); m.box('fan', 'fan', (0, -7, 0), (0, 14, 9))
m.part('sail', 'body', (0, -8, 1), (-20, 0, 0)); m.box('sail', 'sail', (0, -8, 0), (0, 9, 10))
m.part('crest', 'back', (0, -5, 2), (-9, 0, 0)); m.box('crest', 'crest', (0, -4, 0), (0, 5, 7))
m.note('its fins are hands: it stands on them, and they knead the silt')
m.pair('arm', 'all', (7, -4, 7), (0, 26, 24), [('arm', (-1, -2, -2), (5, 4, 4))])
m.pair('hand', 'arm', (4, 0, 0), (0, 6, -6), [('hand', (-1, -1, -2), (4, 2, 5))])
for i, (z, yaw, n) in enumerate(((-1.5, 46, 4), (-0.2, 18, 5), (1.2, -9, 5), (2.5, -38, 4))):
    m.pair('finger%d' % i, 'hand', (2.5, 0.4, z), (0, yaw, 6), [('finger%d' % n, (0, -0.5, -0.5), (n, 1, 1))])
m.pair('web', 'hand', (2.5, 0.5, 0.5), (0, 0, 6), [('web', (0, 0, -4), (4, 0, 8))])


def tooth(h, up):
    """Amber where it stands in the gum, pale towards its point."""
    def f(t):
        if t.face in ('top', 'bottom'):
            return TOOTH[3 if (t.face == 'top') == up else 0]
        from_tip = t.fy if up else t.fh - 1 - t.fy
        return TOOTH[3 if from_tip < max(1, h - 3) else 2 if from_tip < h - 1 else 1 if from_tip < h else 0]
    return f


def hide(name, base=3, cell=2, much=0.16):
    return mottled(name, HIDE, base, much, cell)


def sheet(rows, inks):
    rows = rows.split()
    return lambda t: None if t.face != 'right' else 'clear' if rows[t.fy][t.fx] == '-' else inks[rows[t.fy][t.fx]]


# (a sheet that stands is drawn as it is seen from its right: ahead is to the right)
FAN = '''
--------b
------bbs
----bbskk
--bbskk-k
bbskkkss-
-sskskk--
---sskkkb
---kskkkb
-sskskk--
bbskkkss-
--bbskk-k
----bbskk
------bbs
--------b'''
SAIL = '''
------b---
-----bbk--
---b-bskk-
b--bbbskk-
bk-bskbkkk
-bkbskbskk
-bbbkkbskk
--bbskbbkk
--bbskkbkk'''
CREST = '''
-----b-
---b-bk
b-bbkbk
bkbkkbk
-bbkkbk'''


@m.body
def _(f, g, v):
    for n, b in (('skull', 3), ('dome', 4), ('brow', 4), ('sack', 3), ('hump', 4), ('back', 3), ('stalk', 3), ('arm', 3), ('hand', 4), ('lip', 3), ('rim', 3)):
        f.over(hide(n, b), [n])
    # the gums, and the dark between them
    f.over(lambda t: MAW[3 if (t.fx + 2 * t.fy) % 5 else 4] if t.face == 'top' and t.fy == 1 else MAW[2] if t.face in ('top', 'back') else HIDE[1] if t.fy == 2 else None, ['lip'])
    f.over(lambda t: MAW[2] if t.face == 'top' and t.fx == 0 or t.face == 'right' else HIDE[1] if t.face != 'top' and t.fy == 2 else None, ['rim'])
    f.over(lambda t: MAW[0], ['floor'])

    def palate(t):
        # ribs across it, and the farther in the darker
        if t.face != 'bottom':
            return None
        ahead, side = -t.lz, abs(t.lx)
        if ahead > 14 or side > 7:
            return MAW[4] if (t.fx + t.fy) % 4 else MAW[3]
        deep = 0 if ahead < 4 else 1 if ahead < 9 else 2
        rib = int(ahead + side / 3) % 4 == 0 and side > 0.9
        return MAW[deep + (1 if rib else 0)]
    f.over(palate, ['skull'])
    f.over(lambda t: MAW[0] if t.face == 'front' and t.fy > 5 else None, ['sack'])
    # wrinkles over its nose, nostrils, a scar
    f.over(lambda t: HIDE[1] if t.face == 'top' and int(-t.lz) in (13, 12) and t.fy % 2 == 0 and 3 < t.fx < 12 else None, ['skull'])
    f.over(card('................ .....d....d..... ................ dd..dd....dd..dd'.split(), {'d': HIDE[1]}), ['skull'])
    f.over(lambda t: HIDE[1] if t.face == 'top' and t.fy in (3, 7) and 1 < t.fx < 10 and t.fx not in (5, 6) else None, ['dome'])
    f.over(lambda t: HIDE[0] if t.face in ('left', 'right') and t.fy == 4 else None, ['skull'])
    # along its flanks a row of pale spots, as fish have it
    dots = lambda every, row: lambda t: HIDE[6] if t.face in ('left', 'right') and t.fy == row and t.fx % every == 1 else None
    f.over(dots(3, 4), ['sack']); f.over(dots(3, 3), ['back']); f.over(dots(3, 1), ['stalk'])
    f.over(lambda t: HIDE[1] if t.face in ('left', 'right', 'back') and t.fy >= t.fh - 2 else None, ['sack', 'back'])
    # an eye, on the front of the brow and nowhere else
    f.over(card(['kkkk', 'kEek', 'kEDk', 'kkkk'], {'k': HIDE[0], 'E': EYE[2], 'e': EYE[1], 'D': DARK}), ['brow'])
    f.over(lambda t: HIDE[5 if t.face == 'top' else 1 if t.face == 'bottom' else 4], ['eyelid'])
    f.over(lambda t: HORN[{'top': 3, 'bottom': 0}.get(t.face, 2 - t.fy % 2)], ['horn'])
    f.over(lambda t: HORN[3], ['tip'])
    f.over(lambda t: 'clear' if t.fy == 1 and t.fx % 3 == 1 or t.fy == 1 and t.fx % 7 == 0 else HIDE[2 if t.fy == 0 else 1], ['fringe'])

    def cheek(t):
        # stretched between the jaws: widest where they part, its edge drawn in, folds running back to the hinge, a hole or two
        d, y = 13 - t.fx - 0.5 if t.face == 'right' else t.fx + 0.5, t.fy + 0.5 - 7
        d = -t.lz; k = abs(y) / (0.60 * d + 0.3)
        if k > 1 or d > 7.5 + 5.5 * k * k or (int(d), t.fy) in ((6, 5), (6, 6), (5, 8), (9, 11)):
            return 'clear'
        edge = d > 6.4 + 5.5 * k * k
        fold = abs(k - 0.55) < 0.14 or k < 0.10
        return MAW[4] if edge else MAW[1] if fold else MAW[2] if d < 5 else MAW[3]
    f.over(cheek, ['cheek'])
    for i, (x, h, _l) in enumerate(STAKES):
        f.over(tooth(h, True), ['stake%d' % i])
    for i, (z, h) in enumerate(POSTS):
        f.over(tooth(h, True), ['post%d' % i])
    for i, (x, h, _l) in enumerate(FANGS):
        f.over(tooth(h, False), ['fang%d' % i])
    for i, (z, h) in enumerate(TUSKS):
        f.over(tooth(h, False), ['tusk%d' % i])
    for n in ('rod', 'rodb', 'rodc', 'rodd'):
        f.over(lambda t: ROD[0] if t.fy % 4 == 3 else ROD[2 if t.face == 'top' or t.fx == 0 else 1], [n])
    f.over(lambda t: ROD[2 if t.fy % 3 else 1], ['line'])
    inks = {'b': HIDE[5], 's': HIDE[3], 'k': HIDE[1]}
    f.over(sheet(FAN, inks), ['fan']); f.over(sheet(SAIL, inks), ['sail']); f.over(sheet(CREST, inks), ['crest'])
    for n in (4, 5):
        f.over(lambda t: HORN[3] if t.face == 'left' or t.face != 'right' and int(t.lx) == n - 1 else HIDE[5 if t.face == 'top' else 4 if t.face != 'bottom' else 1], ['finger%d' % n])
    f.over(lambda t: 'clear' if t.fx > 2 and t.fy % 3 != 1 or t.fx == 2 and t.fy in (0, 7) else HIDE[1 if t.fx else 2], ['web'])


def every():
    m.write(); m.save('angler')


def poses():
    """As it waits, and shut."""
    import math as q
    wait = {'head': {'rot': (-58.4, 0, 0)}, 'cheek_left': {'rot': (-29.2, 0, 0)}, 'cheek_right': {'rot': (-29.2, 0, 0)}, 'line': {'rot': (58.4 - 170.2 + 114.6, 0, 0), 'scale': (0.5, 1.04, 0.5)}}
    shut = {'head': {'rot': (-5.7, 0, 0)}, 'cheek_left': {'rot': (-3, 0, 0), 'scale': (1, 0.2, 1)}, 'cheek_right': {'rot': (-3, 0, 0), 'scale': (1, 0.2, 1)}, 'rod': {'rot': (-52, 0, 0)}, 'line': {'scale': (0.5, 1, 0.5)}}
    return wait, shut


if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'look':
        wait, shut = poses()
        ims = [m.look(None, ((-35, 14), (0, 4)), 8, (wait,)), m.look(None, ((-90, 4), (150, 24)), 6, (wait,)), m.look(None, ((-30, 14), (0, 10)), 7, (shut,))]
        w = max(i.width for i in ims); o = Image.new('RGB', (w, sum(i.height for i in ims))); y = 0
        for i in ims:
            o.paste(i.convert('RGB'), (0, y)); y += i.height
        o.save(sys.argv[2]); print(o.size, m.w, m.h, sum(len(p['boxes']) for p in m.parts.values()), 'boxes')
    else:
        every()
