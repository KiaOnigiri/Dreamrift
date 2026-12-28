"""Those who come for what is kept for one night, and the star itself: told and painted as the game makes its own (deep_plain.py): few boxes on whole units, four to six flat tones to a stuff.
    python3 tools/guard_kept_mobs.py              geometry into guard/kept/client, skins into entity/guard
    python3 tools/guard_kept_mobs.py look out.png [thief|star]"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from deep_plain import *
from deep_plain import _hash

JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'guard', 'kept', 'client')
CLOAK = T('221c30', '332b46', '463c5c', '5b4f74', '746790')
SKIN = T('4f5f86', '6b7da6', '8a9cc0')
SACK = T('5a4028', '7a5a38', '99764a', 'b7925e', 'd0ae78')
ROPE = T('8a7a5c', 'cbbb92')
PATCH = T('4c3a86', '6a55ac')
BOOT = T('2c2024', '45333a')
FACE = rgb('0e0a16')
EYE = rgb('ffe27a')
GOLD = T('b5701c', 'e2a332', 'f8d45e', 'fdec9e', 'fffbe2')
COLD = T('564d7c', '7a71a2', 'a49bc6', 'cbc5e0', 'f0edf8')

# ------------------------------------------------------------------ the one with the sack
thief = Great('SackThiefModel', 64, 64, JAVA)
thief.part('body', None, (0, 20, 0))
thief.box('body', 'coat', (-4, -8, -2), (8, 8, 5)); thief.box('body', 'hem', (-5, -2, -3), (10, 3, 7))
thief.part('head', 'body', (0, -8, 0)); thief.box('head', 'hood', (-4, -8, -5), (8, 8, 8)); thief.box('head', 'tip', (-2, -9, 0), (4, 5, 5))
thief.box('head', 'nose', (-1, -4, -7), (2, 3, 2))
thief.note('what it carries its sack with, and what it takes hold of things with')
thief.pair('arm', 'body', (4, -7, 0), (0, 0, 0), [('arm', (0, -1, -1), (3, 8, 3))])
thief.pair('leg', None, (2, 20, 0), (0, 0, 0), [('leg', (-1, 0, -1), (3, 4, 3))])
# (a hair to one side, so that its flanks do not flicker through the hem's)
thief.note('the sack, while there is nothing in it, and when there is')
thief.part('empty', 'body', (0, -7, 3)); thief.box('empty', 'empty', (-3, 0, 0), (6, 7, 2))
thief.part('full', 'body', (0.03, -8, 3)); thief.box('full', 'full', (-5, 0, 0), (10, 9, 8)); thief.box('full', 'neck', (-2, -3, 1), (4, 3, 4))


@thief.body
def _(f, g, v):
    f.over(mottled('coat', CLOAK, 1, 0.16, 3), ['coat'])
    # a hem in tatters: its last row is cut out here and there
    f.over(lambda t: 'clear' if t.face == 'bottom' or t.face not in ('top',) and t.fy == t.fh - 1 and _hash((t.fx + 'right front left back'.split().index(t.face) * 10) // 2, 3, 5) > 0.45 else CLOAK[3 if t.face == 'top' else 1 if t.fy == 0 else 2], ['hem'])
    f.over(mottled('hood', CLOAK, 2, 0.18, 3), ['hood', 'tip'])
    # the edge of the hood, and in it nothing but dark and two eyes
    f.over(card('33333333 3kkkkkk3 3kkkkkk3 3kkkkkk3 3kkkkkk3 3kkkkkk3 23kkkk32 22333322'.split(), {'k': FACE, '3': CLOAK[3], '2': CLOAK[2]}), ['hood'])
    f.over(shine(g, (EYE,), 0.8)(card('........ ........ ........ .yy..yy. ........ ........ ........ ........'.split(), {'y': EYE})), ['hood'])
    f.over(lambda t: CLOAK[4] if t.face == 'top' and t.fy == t.fh - 1 else None, ['hood'])
    f.over(lambda t: SKIN[2 if t.face == 'top' else 0 if t.face == 'bottom' or t.fy == t.fh - 1 else 1], ['nose'])
    # sleeves, and hands that stick out of them
    f.over(lambda t: SKIN[0 if t.face == 'bottom' else 2 if t.fy == 6 else 1] if t.face == 'bottom' or t.face != 'top' and t.fy > 5 else CLOAK[4] if t.face != 'top' and t.fy == 5 else CLOAK[3 if t.face == 'top' else 2 if (t.fx + t.fy // 2) % 3 else 1], ['arm'])
    f.over(lambda t: BOOT[0 if t.face == 'bottom' or t.fy == 3 and t.face != 'top' else 1], ['leg'])
    # sackcloth, sewn where it has been torn
    f.over(mottled('full', SACK, 2, 0.2, 3), ['full'])
    f.over(mottled('empty', SACK, 1, 0.2, 2), ['empty'])
    f.over(mottled('neck', SACK, 3, 0.1, 2), ['neck'])
    f.over(lambda t: SACK[4] if t.face == 'top' and 0 < t.fx < t.fw - 1 and 0 < t.fy < t.fh - 1 and (t.fx // 3 + t.fy // 3) % 2 else SACK[1] if t.face not in ('top', 'bottom') and t.fy == t.fh - 1 else None, ['full'])
    f.over(lambda t: ROPE[t.fx % 2] if t.face not in ('top', 'bottom') and t.fy == 2 else SACK[4] if t.face == 'top' else None, ['neck'])
    f.over(lambda t: ROPE[t.fx % 2] if t.face not in ('top', 'bottom') and t.fy == 1 else None, ['empty'])
    f.over(card('.......... .......... ......r... .....ppppr ....rppPp. .....pPppr .....ppppr ......r.r. ..........'.split(), {'p': PATCH[0], 'P': PATCH[1], 'r': ROPE[1]}, 'back'), ['full'])
    # and through a hole in it one sees what it has got
    f.over(shine(g, GOLD[2:], 0.75)(card('.......... .......... .......... .gG....... .Gww...... ..g....... .......... .......... ..........'.split(), {'g': GOLD[1], 'G': GOLD[2], 'w': GOLD[4]}, 'back')), ['full'])
    f.over(shine(g, GOLD[2:], 0.75)(card('........ ........ .....g.. ....GwG. .....g.. ........ ........ ........ ........'.split(), {'g': GOLD[1], 'G': GOLD[2], 'w': GOLD[4]}, 'left')), ['full'])


# ------------------------------------------------------------------ the hare that is made of dusk
FUR = T('252a4e', '363d6a', '4b5489', '6673a8', '8b99c8')
PALE = T('8b99c8', 'b3bfe0', 'dbe2f4')
ROSE = T('8c5c88', 'c088ac')
hare = Great('DuskHareModel', 64, 32, JAVA)
hare.part('body', None, (0, 17, 1)); hare.box('body', 'body', (-3, -3, -5), (6, 6, 10)); hare.box('body', 'tail', (-1, -4, 5), (2, 3, 2))
hare.part('head', None, (0, 14, -4)); hare.box('head', 'head', (-2.5, -4, -5), (5, 5, 6))
hare.pair('ear', 'head', (1.5, -4, 0), (-14, 0, 9), [('ear', (-1, -8, 0), (2, 8, 1))])
# (its legs stand a hair within its body: in one plane with it they would flicker)
hare.pair('fore', None, (1.97, 18, -2.97), (0, 0, 0), [('fore', (-1, 0, -1), (2, 6, 2))])
hare.pair('hind', None, (3, 17, 2.97), (0, 0, 0), [('haunch', (-1, -1, -2), (2, 6, 5)), ('foot', (-1, 5, -4), (2, 2, 6))])


@hare.body
def _(f, g, v):
    f.over(mottled('body', FUR, 2, 0.16, 3), ['body'])
    f.over(mottled('head', FUR, 2, 0.12, 2), ['head'])
    f.over(mottled('haunch', FUR, 2, 0.16, 2), ['haunch', 'fore', 'foot'])
    # its belly, its chin and the inside of its tail are pale
    f.over(lambda t: PALE[1] if t.face == 'bottom' else PALE[0] if t.face in ('left', 'right') and t.fy == 5 or t.face == 'front' and t.fy > 2 else None, ['body'])
    f.over(lambda t: PALE[2 if t.face in ('back', 'bottom') else 1], ['tail'])
    f.over(card('..... ..... ..n.. .PPP. PPPPP'.split(), {'n': ROSE[1], 'P': PALE[1]}), ['head'])
    f.over(lambda t: PALE[1] if t.face == 'bottom' else PALE[0] if t.face in ('left', 'right') and t.fy == 4 else None, ['head'])
    # one eye on either side
    f.over(shine(g, (EYE,), 0.7)(card('...... ..yk.. ..yk.. ...... ......'.split(), {'y': EYE, 'k': FUR[0]}, 'left')), ['head'])
    f.over(shine(g, (EYE,), 0.7)(card('...... ..ky.. ..ky.. ...... ......'.split(), {'y': EYE, 'k': FUR[0]}, 'right')), ['head'])
    f.over(lambda t: ROSE[1 if t.fy > 3 else 0] if t.face == 'front' and t.fy > 1 else FUR[0] if t.fy < 2 and t.face != 'top' else FUR[2 if t.face != 'back' else 3], ['ear'])
    f.over(lambda t: PALE[1] if t.face != 'top' and t.fy == t.fh - 1 else None, ['fore'])
    f.over(lambda t: PALE[0] if t.face == 'front' or t.face == 'bottom' else FUR[1] if t.fy else FUR[2], ['foot'])


# ------------------------------------------------------------------ the star
star = Great('FallenStarModel', 64, 32, JAVA)
star.part('core'); star.box('core', 'core', (-4, -4, -4), (8, 8, 8))
star.note('six arms, each of two steps: with every piece that is taken one of the twelve is gone')
ARMS = (('up', (0, -4, 0), (0, 0, 0)), ('down', (0, 4, 0), (180, 0, 0)), ('north', (0, 0, -4), (90, 0, 0)), ('south', (0, 0, 4), (-90, 0, 0)), ('west', (-4, 0, 0), (0, 0, -90)), ('east', (4, 0, 0), (0, 0, 90)))
for _i, (_n, _at, _turn) in enumerate(ARMS):
    star.part('arm%d' % _i, 'core', _at, _turn); star.box('arm%d' % _i, 'arm' if not _i else 'arm_%d' % _i, (-2, -4, -2), (4, 4, 4), **({'like': 'arm'} if _i else {}))
    star.part('tip%d' % _i, 'arm%d' % _i, (0, -4, 0)); star.box('tip%d' % _i, 'tip' if not _i else 'tip_%d' % _i, (-1, -3, -1), (2, 3, 2), **({'like': 'tip'} if _i else {}))


def lump(tones):
    """Dark where it is thick, and lighter outwards, till its points are white."""
    def f(t):
        side = 'top bottom right front left back'.split().index(t.face)
        if t.part == 'core':
            # (what one sees of a side of it is its rim: an arm stands on the middle)
            return tones[1 if _hash((t.fx + t.fy // 2 % 2) // 2, t.fy // 2, 7 + 10 * side) > 0.36 else 0]
        if t.part == 'arm':
            if t.face == 'top':
                return tones[3]
            c = 3 if t.fy < 1 else 2 if t.fy < 3 else 1
            return tones[c + (1 if c == 2 and _hash(t.fx // 2, side, 5) > 0.7 else 0)]
        return tones[4 if t.fy < 2 or t.face == 'top' else 3]
    return f


@star.body
def _(f, g, v):
    f.over(lump(COLD if v else GOLD), ['core', 'arm', 'tip'])
    if v:
        # cold, it still has light in its joints
        f.over(lambda t: GOLD[2 if t.fx in (1, 2) else 1] if t.face not in ('top', 'bottom') and t.fy == 3 else None, ['arm'])


def every():
    thief.write(); thief.save('sack_thief', folder='entity/guard/')
    hare.write(); hare.save('dusk_hare', folder='entity/guard/')
    star.write(); star.save('fallen_star', 0, 'entity/guard/'); star.save('fallen_star_cold', 1, 'entity/guard/')
    # what it trails behind it as it falls: lumps of light, dyed as they are drawn
    trail = Image.new('RGBA', (32, 16), rgb('ffffff'))
    for y in range(16):
        for x in range(32):
            if _hash(x // 2, y // 2, 3) > 0.72:
                trail.putpixel((x, y), rgb('e4e0ee'))
    save(trail, 'entity/guard/star_trail.png')


FULL = {'empty': {'show': False}, 'body': {'rot': (14, 0, 0)}, 'head': {'rot': (-10, 0, 0)}, 'arm_right': {'rot': (-168, 0, 14)}, 'arm_left': {'rot': (30, 0, 0)}, 'leg_left': {'rot': (-34, 0, 0)}, 'leg_right': {'rot': (34, 0, 0)}}
EMPTY = {'full': {'show': False}, 'arm_right': {'rot': (-20, 0, 4)}, 'arm_left': {'rot': (14, 0, -4)}}
LIES = {'core': {'rot': (24, 20, 16), 'move': (0, 16, 0)}}


def less(n):
    """The star with only so many of its twelve parts."""
    p = {'core': dict(LIES['core'])}
    for i in range(6):
        p['tip%d' % i] = {'show': n > 6 + i}; p['arm%d' % i] = {'show': n > i}
    return p


if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'look':
        which = sys.argv[3:] or ['thief', 'hare', 'star']; ims = []
        if 'hare' in which:
            ims += [hare.look(None, ((-35, 14), (90, 6), (150, 20), (0, 4)), 12)]
        if 'thief' in which:
            ims += [thief.look(None, ((-30, 12), (30, 12), (0, 4)), 12, (EMPTY,)), thief.look(None, ((-30, 12), (150, 16), (90, 6)), 12, (FULL,))]
        if 'star' in which:
            ims += [star.look(None, ((-30, 18),), 9, (LIES, less(8), less(4), less(1))), star.look(None, ((-30, 18), (40, 30)), 9, (LIES,), 1)]
        w = max(i.width for i in ims); o = Image.new('RGB', (w, sum(i.height for i in ims)), (64, 78, 96)); y = 0
        for i in ims:
            o.paste(i.convert('RGB'), (0, y)); y += i.height
        o.save(sys.argv[2]); print(o.size, thief.w, thief.h, star.w, star.h)
    else:
        every()
