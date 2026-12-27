"""The Anchorman, made as the game would make him: a crab out of whole boxes, an anchor on its back, eyes that look ahead and nowhere else.
    python3 tools/deep_anchorman.py              his geometry into AnchormanModel.java, his skin and what of it shines
    python3 tools/deep_anchorman.py look out.png"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from deep_plain import *
from deep_plain import _hash

SHELL = T('1f2b34', '31414c', '455964', '5c727b', '78908f', '9db0a8')
PALE = T('6f584f', '957a6c', 'b89c88')
CLAW = T('8a745a', 'b8a27e', 'dccba4')
IRON = T('262c34', '3b444d', '545f67', '717d82')
RUST = T('4e281c', '7c4128', 'a5603a')
OAK = T('3e2d22', '5c4532', '7b6048')
SHUT = T('97939a', 'c4c0be', 'ebe6dc')
WEED = T('2a5a4c', '3f7a5e')
EYE = T('b87a2c', 'e8b44a', 'ffe08a')
GOLD = T('5a2c2a', 'd68a3a', 'ffcf7a', 'fff3cc', '9fdcf0')
BLACK = rgb('0c0a12')

m = Great('AnchormanModel', 128, 96)
m.part('body', None, (0, 15, 0))
m.box('body', 'shell', (-12, -5, -8), (24, 6, 17)); m.box('body', 'belly', (-9, 1, -6), (18, 3, 13)); m.box('body', 'face', (-7, -4, -11), (14, 6, 3))
m.note('what lies under the lid, and the lid: a second, higher shell hinged at the back')
m.box('body', 'hoard', (-8, -7, -5), (16, 3, 11))
m.part('lid', 'body', (0, -5, 7)); m.box('lid', 'lid', (-10, -4, -13), (20, 5, 14)); m.box('lid', 'crown', (-7, -6, -11), (14, 2, 10))
m.box('lid', 'barnacle', (-9, -7, -12), (4, 3, 4)); m.box('lid', 'barnacle_low', (6, -6, -6), (3, 2, 3))
m.pair('eye', 'body', (4, -5, -9.5), (0, 0, 0), [('stalk', (-1, -4, -1), (2, 5, 2)), ('ball', (-2, -8, -2), (4, 4, 4))])
m.pair('chap', 'body', (0, 0, -11), (0, 0, 0), [('chap', (0, -1, -1), (3, 4, 1))])
m.note('spikes round the rim of its shell, and two feelers')
for i, (x, z, yaw) in enumerate(((12, -5, 23), (12, 1, 0), (12, 6, -23))):
    m.pair('spike%d' % i, 'body', (x, -3, z), (0, yaw, -14), [('spike', (-1, -1, -1), (4, 2, 2))])
m.pair('feeler', 'body', (2, -4, -11), (-20, -30, 0), [('feeler', (0, -3, -8), (0, 4, 8))])
m.note('six legs, three to a side')
for i in range(6):
    s = 1 if i < 3 else -1
    m.part('leg%d' % i, 'body', (9 * s, 0, (-3.4, 1.5, 6.4)[i % 3])); m.box('leg%d' % i, 'thigh' if not i else 'thigh_%d' % i, (0 if s > 0 else -10, -2, -2), (10, 4, 4), **dict({'like': 'thigh'} if i else {}, **({'mirror': True} if s < 0 else {})))
    m.part('leg%d_shin' % i, 'leg%d' % i, (9 * s, 0, 0)); m.box('leg%d_shin' % i, 'shin' if not i else 'shin_%d' % i, (-1.5, -1, -1.5), (3, 13, 3), **dict({'like': 'shin'} if i else {}, **({'mirror': True} if s < 0 else {})))
m.note('the large claw on its left, the small one with the chain on its right')
m.part('big_arm', 'body', (11, -1, -7)); m.box('big_arm', 'big_arm', (-2, -2, -8), (4, 4, 10))
m.part('big_hand', 'big_arm', (0, 0, -8)); m.box('big_hand', 'big_hand', (-4, -5, -9), (8, 9, 10)); m.box('big_hand', 'big_finger', (-3, 0, -16), (6, 3, 7))
m.part('big_jaw', 'big_hand', (0, -3, -8)); m.box('big_jaw', 'big_jaw', (-3, -2, -9), (6, 4, 8))
m.part('small_arm', 'body', (-11, -1, -7)); m.box('small_arm', 'small_arm', (-2, -2, -7), (4, 4, 9))
m.part('small_hand', 'small_arm', (0, 0, -7)); m.box('small_hand', 'small_hand', (-2, -3, -7), (4, 6, 8)); m.box('small_hand', 'small_finger', (-1, 1, -12), (2, 2, 5))
m.part('small_jaw', 'small_hand', (0, -1, -6)); m.box('small_jaw', 'small_jaw', (-1, -2, -6), (2, 2, 5))
m.note('the anchor on its back: the ring made fast behind the lid, the stock across, the shank with a chain wound about it, the arms with their palms up in the air')
m.part('anchor', 'body', (0, -7, 8.5), (-17, 0, 0)); m.box('anchor', 'shank', (-2, -24, -2), (4, 25, 4)); m.box('anchor', 'stock', (-11, -7, -3), (22, 3, 3)); m.box('anchor', 'top', (-6, -29, -2), (12, 5, 4))
m.pair('fluke', 'anchor', (5, -26.5, 0), (0, 0, 36), [('fluke', (-1, -2, -2), (10, 4, 4))])
m.pair('palm', 'fluke', (7, 0, 0), (0, 0, 20), [('palm', (0, -3, -4), (3, 9, 8))])
m.part('coil0', 'anchor', (0, -11, 0), (0, 0, 7)); m.box('coil0', 'coil', (-3, -2, -3), (6, 4, 6))
m.part('coil1', 'anchor', (0, -17, 0), (0, 23, -7)); m.box('coil1', 'coil_', (-3, -2, -3), (6, 4, 6), like='coil')
m.part('link', 'anchor', (3, -10, 2), (0, 23, -12)); m.box('link', 'link', (0, 0, -1.5), (0, 10, 3))


@m.body
def _(f, g, v):
    for n, b, much in (('shell', 2, 0.18), ('lid', 3, 0.18), ('crown', 3, 0.18), ('face', 2, 0.1), ('stalk', 2, 0.1), ('thigh', 3, 0.14), ('shin', 2, 0.14), ('big_arm', 2, 0.14), ('big_hand', 3, 0.16), ('small_arm', 2, 0.14), ('small_hand', 3, 0.16)):
        f.over(mottled(n, SHELL, b, much, 2), [n])
    f.over(mottled('belly', PALE, 1, 0.2, 3), ['belly'])
    # the shell: its rim worn pale, a furrow to either side of the middle
    f.over(lambda t: SHELL[5 if (t.fx // 2) % 3 else 4] if t.face != 'bottom' and t.face != 'top' and t.fy == 0 else SHELL[1] if t.face not in ('top', 'bottom') and t.fy == t.fh - 1 else None, ['shell', 'lid'])
    f.over(lambda t: SHELL[2] if t.face == 'top' and abs(int(t.lx + 20) - 20 + 0.5) in (3.5,) and t.fy % 4 != 3 else None, ['crown'])
    f.over(lambda t: SHELL[1] if t.face == 'bottom' else None, ['lid', 'crown'])
    # weed over one edge of it
    f.over(lambda t: WEED[(t.fx + t.fy) % 3 == 0] if t.lx > 3 and t.face in ('front', 'left') and t.fy < 1 + int(_hash(t.fx, 9, 3) * 4) and _hash(t.fx // 2, 7, 3) > 0.35 else WEED[(t.fx + t.fy) % 3 == 0] if t.face == 'top' and t.lx > 6 and t.lz < -8 else None, ['lid'])
    f.over(lambda t: BLACK if t.face == 'top' and 0 < t.fx < t.fw - 1 and 0 < t.fy < t.fh - 1 else SHUT[2 if t.face == 'top' else 1 if t.fx % 2 else 0], ['barnacle', 'barnacle_low'])
    # a face: a broad mouth, and chaps before it
    f.over(card('.............. .............. ..kkkkkkkkkk.. ..kppppppppk.. .............. ..............'.split(), {'k': SHELL[0], 'p': PALE[0]}), ['face'])
    f.over(lambda t: PALE[2 if t.fy < 3 else 1] if t.face != 'bottom' else PALE[0], ['chap'])
    # eyes that look ahead, each with a slit lying level
    f.over(lambda t: EYE[2 if t.face == 'top' else 0 if t.face in ('bottom', 'back') else 1], ['ball'])
    f.over(shine(g, (EYE[2], EYE[1]), 0.3)(card('yYYy yYYy kkkk yyyy'.split(), {'y': EYE[1], 'Y': EYE[2], 'k': BLACK})), ['ball'])
    f.over(lambda t: SHELL[5 if t.lx > 1 else 3], ['spike'])
    f.over(sheetful('------ss -----s-- ---ss--- -ss----- s-------'.split()), ['feeler'])
    f.over(lambda t: SHELL[4] if t.face == 'top' else BLACK if t.face == 'bottom' or t.fy >= t.fh - 2 else SHELL[1] if t.fy == t.fh - 3 else SHELL[4] if t.fy < 2 else None, ['shin'])
    f.over(lambda t: SHELL[4] if t.face == 'top' and t.fx > 6 else None, ['thigh'])
    # claws: their fingers end in horn, and have teeth where they meet

    def horn(tip, meets):
        def h(t):
            far = t.lz - tip
            if t.face == 'front' or far < 3:
                return CLAW[2 if t.face == 'top' else 0 if t.face == 'bottom' else 1]
            if t.face in ('left', 'right') and t.fy == (0 if meets == 'top' else t.fh - 1):
                return CLAW[2] if int(far) % 2 == 0 else SHELL[0]
            return CLAW[1] if t.face == meets else SHELL[3 if t.face == 'top' else 2]
        return h
    for n, tip, meets in (('big_finger', -16, 'top'), ('big_jaw', -9, 'bottom'), ('small_finger', -12, 'top'), ('small_jaw', -6, 'bottom')):
        f.over(horn(tip, meets), [n])
    # iron, and rust that begins at its edges and runs down

    def iron(n, least):
        own = sum(ord(c) for c in n)

        def h(t):
            q = _hash(t.fx // 2, t.fy // 3, own + 10 * ord(t.face[0]))
            if q > least:
                return RUST[2 if q > 0.94 else 1 if t.fy % 3 else 0]
            return IRON[max(0, min(3, 2 + (1 if t.face == 'top' else -1 if t.face == 'bottom' or _hash(t.fx // 2, t.fy // 2, own) < 0.2 else 0)))]
        return h
    for n in ('shank', 'top', 'fluke', 'palm'):
        f.over(iron(n, 0.74), [n])
    f.over(lambda t: IRON[3] if t.face in ('left', 'right') and (t.fx in (0, t.fw - 1) or t.fy in (0, t.fh - 1)) else None, ['palm'])
    f.over(lambda t: IRON[1 if t.face != 'top' else 2] if abs(t.lx) > 9 or 4 < abs(t.lx) < 6 else OAK[2 if t.face == 'top' else 0 if t.face == 'bottom' or (t.fx + t.fy * 5) % 7 == 0 else 1], ['stock'])
    # the chain: links flat and on edge by turns
    f.over(lambda t: (RUST[1 if t.fy % 2 else 2] if t.fx % 3 != 2 else RUST[0]) if t.face not in ('top', 'bottom') else IRON[1], ['coil'])
    f.over(lambda t: 'clear' if t.fx == 1 and t.fy % 5 in (1, 2, 3) else RUST[1 if t.fy % 5 else 2], ['link'])

    def hoard(t):
        if t.face == 'top':
            q = _hash(t.fx, t.fy, 21)
            return GOLD[4] if q > 0.95 else GOLD[3] if q > 0.84 else GOLD[2] if q > 0.55 else GOLD[1] if q > 0.3 else GOLD[0]
        return GOLD[1] if t.fy == 0 and t.fx % 3 else GOLD[0]
    f.over(shine(g, GOLD[2:])(hoard), ['hoard'])


def sheetful(rows):
    return lambda t: None if t.face != 'right' else SHELL[4 if t.fy % 2 else 3] if t.fy < len(rows) and rows[t.fy][t.fx] != '-' else 'clear'


def every():
    m.write(); m.save('anchorman')


def pose():
    p = {}
    for i in range(6):
        s = 1 if i < 3 else -1; k = i % 3
        p['leg%d' % i] = {'rot': (0, math.degrees(-s * (k - 1) * 0.42 - s * 0.06), math.degrees(s * -0.46))}; p['leg%d_shin' % i] = {'rot': (0, 0, math.degrees(-s * -0.46 - s * 0.10))}
    p['big_arm'] = {'rot': (6, 19, 0)}; p['big_hand'] = {'rot': (0, -35, 0)}; p['big_jaw'] = {'rot': (-16, 0, 0)}; p['small_arm'] = {'rot': (6, -17, 0)}; p['small_hand'] = {'rot': (0, 26, 0)}; p['small_jaw'] = {'rot': (-7, 0, 0)}
    p['eye_left'] = {'rot': (0, 0, 9)}; p['eye_right'] = {'rot': (0, 0, -9)}
    return p


def lies():
    """As it lies under its own anchor, its lid open."""
    p = pose()
    for i in range(6):
        s = 1 if i < 3 else -1; k = i % 3
        p['leg%d' % i] = {'rot': (0, math.degrees(-s * (k - 1) * 0.42), math.degrees(s * 0.16))}; p['leg%d_shin' % i] = {'rot': (0, 0, math.degrees(-s * 0.62))}
    p['body'] = {'move': (0, 4.5, 0)}; p['anchor'] = {'rot': (110, 0, 8), 'move': (0, -4, -2)}; p['lid'] = {'rot': (-6, 0, -49), 'move': (-5, -1.5, 0)}
    return p


if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'look':
        ims = [m.look(None, ((-35, 14), (0, 8)), 9, (pose(),)), m.look(None, ((-90, 4), (145, 20)), 9, (pose(),)), m.look(None, ((-35, 24),), 9, (lies(),))]
        w = max(i.width for i in ims); o = Image.new('RGB', (w, sum(i.height for i in ims))); y = 0
        for i in ims:
            o.paste(i.convert('RGB'), (0, y)); y += i.height
        o.save(sys.argv[2]); print(o.size, m.w, m.h, sum(len(p['boxes']) for p in m.parts.values()), 'boxes')
    else:
        every()
